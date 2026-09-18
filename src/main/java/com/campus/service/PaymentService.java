package com.campus.service;

import com.campus.common.BizException;
import com.campus.common.Constants;
import com.campus.entity.Appointment;
import com.campus.entity.Payment;
import com.campus.entity.PaymentItem;
import com.campus.mapper.AppointmentMapper;
import com.campus.mapper.PaymentItemMapper;
import com.campus.mapper.PaymentMapper;
import com.campus.mapper.PrescriptionMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 收费缴费服务：医生开具处方/检查、预约挂号均会生成待缴费单，病人在此完成支付。
 * 支付成功后联动更新相关单据(如处方)状态为"已缴费"。
 */
@Service
public class PaymentService {

    @Autowired
    private PaymentMapper paymentMapper;

    @Autowired
    private PaymentItemMapper paymentItemMapper;

    @Autowired
    private PrescriptionMapper prescriptionMapper;

    @Autowired
    private AppointmentMapper appointmentMapper;

    /** 病人当前待缴费列表 */
    public List<Payment> listPending(Long patientId) {
        return paymentMapper.selectPendingOfPatient(patientId);
    }

    /** 病人历史缴费单(全部) */
    public List<Payment> listPayments(Long patientId) {
        return paymentMapper.selectByPatient(patientId);
    }

    public List<PaymentItem> listItems(Long paymentId) {
        return paymentItemMapper.selectByPayment(paymentId);
    }

    /** 病人确认支付：更新缴费单并联动单据状态 */
    @Transactional
    public void pay(Long paymentId, Long patientId) {
        Payment payment = paymentMapper.selectById(paymentId);
        if (payment == null || !payment.getPatientId().equals(patientId)) {
            throw new BizException("缴费单不存在");
        }
        if (Constants.PAY_PAID.equals(payment.getStatus())) {
            throw new BizException("该单据已缴费，请勿重复支付");
        }
        paymentMapper.updateStatus(paymentId, Constants.PAY_PAID, LocalDateTime.now());
        if (Constants.PAY_TYPE_MED.equals(payment.getPayType())) {
            // 支付药费成功后，对应处方置为"已缴费"
            prescriptionMapper.updateStatus(payment.getOrderId(), Constants.PRES_PAID);
        }
    }

    /**
     * 病人申请退费：仅"挂号费"支持退费(药品费、检查费不可退)。
     * 退费成功后缴费单置为"已取消"，并联动将对应预约单置为"已取消"；
     * "已完成"的预约不允许退费。
     */
    @Transactional
    public void refund(Long paymentId, Long patientId) {
        Payment payment = paymentMapper.selectById(paymentId);
        if (payment == null || !payment.getPatientId().equals(patientId)) {
            throw new BizException("缴费单不存在");
        }
        if (!Constants.PAY_TYPE_REG.equals(payment.getPayType())) {
            throw new BizException("仅挂号费支持退费");
        }
        if (!Constants.PAY_PAID.equals(payment.getStatus())) {
            throw new BizException("仅已缴费的单据可退费");
        }
        Appointment appt = appointmentMapper.selectById(payment.getOrderId());
        if (appt == null) {
            throw new BizException("关联预约单不存在");
        }
        if (Constants.APPT_FINISHED.equals(appt.getStatus())) {
            throw new BizException("该预约已完成就诊，不可退费");
        }
        LocalDateTime now = LocalDateTime.now();
        paymentMapper.updateStatus(paymentId, Constants.PAY_CANCELED, now);
        // 联动：预约单置为"已取消"
        appointmentMapper.updateStatus(appt.getId(), Constants.APPT_CANCELED, now);
    }
}
