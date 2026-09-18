package com.campus.service;

import com.campus.common.BizException;
import com.campus.common.Constants;
import com.campus.entity.*;
import com.campus.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 就诊与病历服务：病历录入、检查项目开具与结果记录、病人病历/报告查询。
 */
@Service
public class MedicalRecordService {

    @Autowired
    private VisitMapper visitMapper;

    @Autowired
    private MedicalRecordMapper medicalRecordMapper;

    @Autowired
    private CheckReportMapper checkReportMapper;

    @Autowired
    private PatientMapper patientMapper;

    @Autowired
    private AppointmentMapper appointmentMapper;

    @Autowired
    private PaymentMapper paymentMapper;

    @Autowired
    private PaymentItemMapper paymentItemMapper;

    /** 某次就诊的检查报告(医生端) */
    public List<CheckReport> listReportsByVisit(Long visitId) {
        return checkReportMapper.selectByVisit(visitId);
    }

    public Visit getVisit(Long visitId) {
        Visit visit = visitMapper.selectById(visitId);
        if (visit == null) {
            throw new BizException("就诊记录不存在");
        }
        return visit;
    }

    public Patient getPatient(Long patientId) {
        Patient patient = patientMapper.selectById(patientId);
        if (patient == null) {
            throw new BizException("病人档案不存在");
        }
        return patient;
    }

    /** 病人本人的就诊记录列表(用于病历/报告查询) */
    public List<Visit> listVisits(Long patientId) {
        return visitMapper.selectByPatient(patientId);
    }

    /** 医生问诊：将主诉/症状与诊断写入就诊记录 */
    public void saveDiagnosis(Long visitId, String complaints, String diagnosis) {
        Visit visit = getVisit(visitId);
        if (!Constants.VISIT_VISITING.equals(visit.getStatus())) {
            throw new BizException("该就诊已结束，不能继续补录");
        }
        if (complaints == null || complaints.isBlank()) {
            throw new BizException("主要症状不能为空");
        }
        if (diagnosis == null || diagnosis.isBlank()) {
            throw new BizException("诊断结论不能为空");
        }
        visitMapper.updateDiagnosis(visitId, complaints.trim(), diagnosis.trim());
    }

    /** 医生保存电子病历：关联就诊记录，必填项校验 */
    @Transactional
    public MedicalRecord saveRecord(Long visitId, String medicalHistory, String checkAdvice,
                                    String treatment, String content) {
        Visit visit = getVisit(visitId);
        if (!Constants.VISIT_VISITING.equals(visit.getStatus())) {
            throw new BizException("该就诊已结束，不能继续录入病历");
        }
        if ((medicalHistory == null || medicalHistory.isBlank())
                && (checkAdvice == null || checkAdvice.isBlank())
                && (treatment == null || treatment.isBlank())
                && (content == null || content.isBlank())) {
            throw new BizException("病历内容不能为空，请至少填写一项");
        }
        // 一份就诊记录对应一份病历：已存在则更新，不存在才新增
        MedicalRecord exist = medicalRecordMapper.selectByVisit(visitId);
        if (exist != null) {
            exist.setMedicalHistory(medicalHistory);
            exist.setCheckAdvice(checkAdvice);
            exist.setTreatment(treatment);
            exist.setContent(content);
            medicalRecordMapper.update(exist);
            return exist;
        }
        MedicalRecord record = new MedicalRecord();
        record.setVisitId(visitId);
        record.setMedicalHistory(medicalHistory);
        record.setCheckAdvice(checkAdvice);
        record.setTreatment(treatment);
        record.setContent(content);
        medicalRecordMapper.insert(record);
        return record;
    }

    /** 医生开具检查项目：生成"待出"检查报告并同步生成检查费缴费单 */
    @Transactional
    public CheckReport openCheckItem(Long visitId, String itemName, BigDecimal fee) {
        Visit visit = getVisit(visitId);
        if (itemName == null || itemName.isBlank()) {
            throw new BizException("检查项目不能为空");
        }
        // 检查费用不可为负数或零(为空时按服务端默认值处理)
        if (fee != null && fee.signum() <= 0) {
            throw new BizException("检查费用必须大于0");
        }
        CheckReport report = new CheckReport();
        report.setVisitId(visitId);
        report.setPatientId(visit.getPatientId());
        report.setDoctorId(visit.getDoctorId());
        report.setItemName(itemName.trim());
        report.setStatus(Constants.REPORT_PENDING);
        checkReportMapper.insert(report);

        BigDecimal amount = fee == null ? new BigDecimal("100.00") : fee;
        Payment payment = new Payment();
        payment.setPatientId(visit.getPatientId());
        payment.setPayType(Constants.PAY_TYPE_CHECK);
        payment.setOrderId(report.getId());
        payment.setTotalAmount(amount);
        payment.setStatus(Constants.PAY_PENDING);
        paymentMapper.insert(payment);
        PaymentItem item = new PaymentItem();
        item.setPaymentId(payment.getId());
        item.setItemName("检查费-" + report.getItemName());
        item.setAmount(amount);
        paymentItemMapper.insert(item);
        return report;
    }

    /** 医生录入检查结果：将报告置为"已出" */
    public void recordCheckResult(Long reportId, String result) {
        CheckReport report = checkReportMapper.selectById(reportId);
        if (report == null) {
            throw new BizException("检查报告不存在");
        }
        if (result == null || result.isBlank()) {
            throw new BizException("检查结果不能为空");
        }
        checkReportMapper.updateResult(reportId, result.trim(), Constants.REPORT_DONE);
    }

    /** 医生结束本次就诊：就诊记录与预约单置为"已完成"(须先完成问诊：主诉与诊断必填) */
    @Transactional
    public void finishVisit(Long visitId) {
        Visit visit = getVisit(visitId);
        if (visit.getComplaints() == null || visit.getComplaints().isBlank()
                || visit.getDiagnosis() == null || visit.getDiagnosis().isBlank()) {
            throw new BizException("请先填写主诉与诊断，再结束就诊");
        }
        visitMapper.updateStatus(visitId, Constants.VISIT_FINISHED);
        appointmentMapper.updateStatus(visit.getAppointmentId(), Constants.APPT_FINISHED, LocalDateTime.now());
    }

    // ================= 病人查询(只读) =================

    public List<MedicalRecord> listRecords(Long patientId) {
        return medicalRecordMapper.selectByPatient(patientId);
    }

    public List<CheckReport> listCheckReports(Long patientId) {
        return checkReportMapper.selectByPatient(patientId);
    }
}
