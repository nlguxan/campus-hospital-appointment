package com.campus.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 处方表(t_prescription)：医生为就诊开具的药方主记录。
 */
@Data
public class Prescription {

    private Long id;

    private Long visitId;

    private Long doctorId;

    private Long patientId;

    private BigDecimal totalAmount;

    /** 状态 待缴费/已缴费/已取消 */
    private String status;

    private LocalDateTime createTime;

    private String patientName;

    private String doctorName;
}
