package com.campus.service;

import com.campus.common.BizException;
import com.campus.common.Constants;
import com.campus.dto.CreatePrescriptionDTO;
import com.campus.entity.*;
import com.campus.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * 医生处方开具服务：药品检索、库存校验、生成处方与明细、扣减库存、生成缴费单。
 */
@Service
public class PrescriptionService {

    @Autowired
    private PrescriptionMapper prescriptionMapper;

    @Autowired
    private PrescriptionItemMapper prescriptionItemMapper;

    @Autowired
    private MedicineMapper medicineMapper;

    @Autowired
    private VisitMapper visitMapper;

    @Autowired
    private PaymentMapper paymentMapper;

    @Autowired
    private PaymentItemMapper paymentItemMapper;

    /** 可开方药品(在用) */
    public List<Medicine> listInUse() {
        return medicineMapper.selectInUse();
    }

    /** 提交处方：校验库存 → 生成处方与明细 → 扣库存 → 生成待缴费单 */
    @Transactional
    public Prescription create(Long doctorId, CreatePrescriptionDTO dto) {
        if (dto.getVisitId() == null || dto.getItems() == null || dto.getItems().isEmpty()) {
            throw new BizException("处方至少包含一条药品明细");
        }
        Visit visit = visitMapper.selectById(dto.getVisitId());
        if (visit == null || !visit.getDoctorId().equals(doctorId)) {
            throw new BizException("就诊记录不存在");
        }
        if (!Constants.VISIT_VISITING.equals(visit.getStatus())) {
            throw new BizException("该就诊已结束，不能开方");
        }

        // 逐项校验并计算金额
        BigDecimal total = BigDecimal.ZERO;
        for (CreatePrescriptionDTO.Item it : dto.getItems()) {
            Medicine m = medicineMapper.selectById(it.getMedicineId());
            if (m == null || !Constants.MEDICINE_ON.equals(m.getStatus())) {
                throw new BizException("药品不存在或已停用");
            }
            if (it.getQuantity() == null || it.getQuantity() <= 0) {
                throw new BizException("药品数量必须大于0");
            }
            if (it.getUsage() == null || it.getUsage().isBlank()) {
                throw new BizException("用法用量不能为空");
            }
            if (m.getStock() < it.getQuantity()) {
                throw new BizException("药品库存不足：" + m.getName());
            }
            BigDecimal amount = m.getPrice().multiply(BigDecimal.valueOf(it.getQuantity()));
            total = total.add(amount);
        }

        Prescription pr = new Prescription();
        pr.setVisitId(visit.getId());
        pr.setDoctorId(doctorId);
        pr.setPatientId(visit.getPatientId());
        pr.setTotalAmount(total);
        pr.setStatus(Constants.PRES_PENDING);
        prescriptionMapper.insert(pr);

        for (CreatePrescriptionDTO.Item it : dto.getItems()) {
            Medicine m = medicineMapper.selectById(it.getMedicineId());
            PrescriptionItem pi = new PrescriptionItem();
            pi.setPrescriptionId(pr.getId());
            pi.setMedicineId(m.getId());
            pi.setQuantity(it.getQuantity());
            pi.setUsage(it.getUsage().trim());
            pi.setPrice(m.getPrice());
            pi.setAmount(m.getPrice().multiply(BigDecimal.valueOf(it.getQuantity())));
            prescriptionItemMapper.insert(pi);
            // 提交处方即扣减库存
            medicineMapper.updateStock(m.getId(), -it.getQuantity());
        }

        // 生成待缴费单
        Payment payment = new Payment();
        payment.setPatientId(visit.getPatientId());
        payment.setPayType(Constants.PAY_TYPE_MED);
        payment.setOrderId(pr.getId());
        payment.setTotalAmount(total);
        payment.setStatus(Constants.PAY_PENDING);
        paymentMapper.insert(payment);
        PaymentItem item = new PaymentItem();
        item.setPaymentId(payment.getId());
        item.setItemName("处方费");
        item.setAmount(total);
        paymentItemMapper.insert(item);

        return prescriptionMapper.selectById(pr.getId());
    }

    public List<Prescription> listByVisit(Long visitId) {
        return prescriptionMapper.selectByVisit(visitId);
    }

    public List<Prescription> listByPatient(Long patientId) {
        return prescriptionMapper.selectByPatient(patientId);
    }

    public List<PrescriptionItem> listItems(Long prescriptionId) {
        return prescriptionItemMapper.selectByPrescription(prescriptionId);
    }
}
