package com.campus.service;

import com.campus.common.BizException;
import com.campus.common.Constants;
import com.campus.entity.Appointment;
import com.campus.entity.Payment;
import com.campus.entity.Visit;
import com.campus.mapper.AppointmentMapper;
import com.campus.mapper.PaymentMapper;
import com.campus.mapper.VisitMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 接诊叫号服务：生成候诊队列、叫号并创建就诊记录、过号处理。
 * 对应功能点 2-1。
 */
@Service
public class ReceptionService {

    @Autowired
    private AppointmentMapper appointmentMapper;

    @Autowired
    private VisitMapper visitMapper;

    @Autowired
    private PaymentMapper paymentMapper;

    /** 医生当日候诊队列 */
    public List<Appointment> getQueue(Long doctorId) {
        return appointmentMapper.selectQueue(doctorId, LocalDate.now());
    }

    /** 叫号：校验挂号费已缴 → 创建"就诊中"就诊记录 → 预约单置为"就诊中" */
    @Transactional
    public Visit callNumber(Long doctorId, Long appointmentId) {
        Appointment appt = appointmentMapper.selectById(appointmentId);
        if (appt == null || !appt.getDoctorId().equals(doctorId)) {
            throw new BizException("预约单不存在");
        }
        if (!Constants.APPT_BOOKED.equals(appt.getStatus())) {
            throw new BizException("该号状态不可叫号");
        }
        Payment payment = paymentMapper.selectByOrderAndType(appointmentId, Constants.PAY_TYPE_REG);
        if (payment == null || !Constants.PAY_PAID.equals(payment.getStatus())) {
            throw new BizException("该号挂号费未缴，请先缴费");
        }
        Visit visit = new Visit();
        visit.setAppointmentId(appt.getId());
        visit.setPatientId(appt.getPatientId());
        visit.setDoctorId(doctorId);
        visit.setStatus(Constants.VISIT_VISITING);
        visitMapper.insert(visit);
        appointmentMapper.updateStatus(appt.getId(), Constants.APPT_VISITING, null);
        return visitMapper.selectById(visit.getId());
    }

    /** 过号处理：将预约单置为"已取消"并从队列移除 */
    public void markNoShow(Long doctorId, Long appointmentId) {
        Appointment appt = appointmentMapper.selectById(appointmentId);
        if (appt == null || !appt.getDoctorId().equals(doctorId)) {
            throw new BizException("预约单不存在");
        }
        appointmentMapper.updateStatus(appt.getId(), Constants.APPT_CANCELED, LocalDateTime.now());
    }
}
