package com.campus.service;

import com.campus.common.BizException;
import com.campus.common.Constants;
import com.campus.dto.CreateAppointmentDTO;
import com.campus.dto.StatisticsVO;
import com.campus.entity.Appointment;
import com.campus.entity.Doctor;
import com.campus.entity.Payment;
import com.campus.entity.PaymentItem;
import com.campus.entity.Visit;
import com.campus.mapper.AppointmentMapper;
import com.campus.mapper.DoctorMapper;
import com.campus.mapper.PaymentItemMapper;
import com.campus.mapper.PaymentMapper;
import com.campus.mapper.VisitMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 预约挂号服务：号源校验、预约/取消、病人预约查询、管理员组合查询。
 */
@Service
public class AppointmentService {

    @Autowired
    private AppointmentMapper appointmentMapper;

    @Autowired
    private DoctorMapper doctorMapper;

    @Autowired
    private PaymentMapper paymentMapper;

    @Autowired
    private PaymentItemMapper paymentItemMapper;

    @Autowired
    private VisitMapper visitMapper;

    /** 病人预约挂号 */
    @Transactional
    public Appointment book(Long patientId, CreateAppointmentDTO dto) {
        if (dto.getDoctorId() == null || dto.getAppointDate() == null || dto.getTimeSlot() == null
                || dto.getTimeSlot().isBlank()) {
            throw new BizException("请选择医生、日期与时段");
        }
        // 不可预约今天之前的日期
        if (dto.getAppointDate().isBefore(LocalDate.now())) {
            throw new BizException("不能预约今天之前的日期");
        }
        Doctor doctor = doctorMapper.selectById(dto.getDoctorId());
        if (doctor == null) {
            throw new BizException("医生不存在");
        }
        // 医生账户须为"正常"状态方可参与接诊(被冻结/停用的医生不可预约)
        if (!Constants.USER_NORMAL.equals(doctor.getUserStatus())) {
            throw new BizException("该医生当前不可预约，请更换医生");
        }
        // 号源上限校验
        int booked = appointmentMapper.countBookedByDoctorAndDate(doctor.getId(), dto.getAppointDate());
        if (booked >= doctor.getDailyQuota()) {
            throw new BizException("该医生当日号源已满，请更换医生或时段");
        }
        // 重复预约校验
        if (appointmentMapper.countRepeat(patientId, doctor.getId(), dto.getAppointDate(), dto.getTimeSlot()) > 0) {
            throw new BizException("您已预约该医生该时段，请勿重复预约");
        }
        Appointment appt = new Appointment();
        appt.setPatientId(patientId);
        appt.setDoctorId(doctor.getId());
        appt.setDeptId(doctor.getDeptId());
        appt.setAppointDate(dto.getAppointDate());
        appt.setTimeSlot(dto.getTimeSlot());
        appt.setQueueNo(appointmentMapper.maxQueueNo(doctor.getId(), dto.getAppointDate()) + 1);
        appt.setRegFee(doctor.getRegFee());
        appt.setStatus(Constants.APPT_BOOKED);
        appointmentMapper.insert(appt);
        // 生成挂号费缴费单
        generateRegPayment(patientId, appt);
        return appointmentMapper.selectById(appt.getId());
    }

    private void generateRegPayment(Long patientId, Appointment appt) {
        Payment payment = new Payment();
        payment.setPatientId(patientId);
        payment.setPayType(Constants.PAY_TYPE_REG);
        payment.setOrderId(appt.getId());
        payment.setTotalAmount(appt.getRegFee() == null ? BigDecimal.ZERO : appt.getRegFee());
        payment.setStatus(Constants.PAY_PENDING);
        paymentMapper.insert(payment);
        PaymentItem item = new PaymentItem();
        item.setPaymentId(payment.getId());
        item.setItemName("挂号费-" + appt.getTimeSlot());
        item.setAmount(payment.getTotalAmount());
        paymentItemMapper.insert(item);
        public void cancel(Long appointmentId, Long patientId) {
    }

    /** 病人取消预约：仅"已预约"状态可取消；联动将该预约对应的挂号费缴费单一并置为"已取消" */
    @Transactional
        Appointment appt = appointmentMapper.selectById(appointmentId);
        if (appt == null || !appt.getPatientId().equals(patientId)) {
            throw new BizException("预约单不存在");
        }
        if (!Constants.APPT_BOOKED.equals(appt.getStatus())) {
            throw new BizException("该预约已就诊中/已完成/已取消，不可取消");
        }
        LocalDateTime now = LocalDateTime.now();
        appointmentMapper.updateStatus(appt.getId(), Constants.APPT_CANCELED, now);
        Payment payment = paymentMapper.selectByOrderAndType(appt.getId(), Constants.PAY_TYPE_REG);
        if (payment != null && !Constants.PAY_CANCELED.equals(payment.getStatus())) {
            paymentMapper.updateStatus(payment.getId(), Constants.PAY_CANCELED, now);
        }
    }

    public List<Appointment> listMyAppointments(Long patientId) {
        return appointmentMapper.selectByPatient(patientId);
    }

    /** 管理员组合查询预约单 */
    public List<Appointment> queryRecords(LocalDate date, Long deptId, Long doctorId, Long patientId, String status) {
        return appointmentMapper.selectByCondition(date, deptId, doctorId, patientId, status);
    }

    /** 管理员组合查询就诊记录 */
    public List<Visit> queryVisits(LocalDate date, Long doctorId, Long patientId, String status) {
        return visitMapper.selectByCondition(date, doctorId, patientId, status);
    }

    /** 管理员统计报表：预约/就诊计数与收费汇总 */
    public StatisticsVO statistics() {
        StatisticsVO vo = new StatisticsVO();
        List<Appointment> all = appointmentMapper.selectByCondition(null, null, null, null, null);
        vo.setAppointTotal(all.size());
        vo.setAppointBooked((int) all.stream().filter(a -> Constants.APPT_BOOKED.equals(a.getStatus())).count());
        vo.setAppointVisiting((int) all.stream().filter(a -> Constants.APPT_VISITING.equals(a.getStatus())).count());
        vo.setAppointFinished((int) all.stream().filter(a -> Constants.APPT_FINISHED.equals(a.getStatus())).count());
        vo.setAppointCanceled((int) all.stream().filter(a -> Constants.APPT_CANCELED.equals(a.getStatus())).count());

        List<Visit> visits = visitMapper.selectByCondition(null, null, null, null);
        vo.setVisitTotal(visits.size());
        vo.setVisitFinished((int) visits.stream().filter(v -> Constants.VISIT_FINISHED.equals(v.getStatus())).count());

        BigDecimal paid = paymentMapper.sumPaidAmount();
        vo.setPaidAmount(paid == null ? BigDecimal.ZERO : paid);
        vo.setDeptAppointStats(paymentMapper.countAppointByDept());
        return vo;
    }
}
