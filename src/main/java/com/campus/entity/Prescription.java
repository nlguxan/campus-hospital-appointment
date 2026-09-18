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

    /** 病人姓名(展示用，关联查询填充) */
    private String patientName;

    /** 医生姓名(展示用，关联查询填充) */
    private String doctorName;
}
