package com.campus.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 处方表(t_prescription)：医生为就诊开具的药方主记录。
 */
@Data
public class Prescription {

    /** 处方ID */
    private Long id;

    /** 就诊记录id */
    private Long visitId;

    /** 医生id */
    private Long doctorId;

    /** 病人id */
    private Long patientId;

    /** 总金额 */
    private BigDecimal totalAmount;

    /** 状态 待缴费/已缴费/已取消 */
    private String status;

    /** 开方时间 */
    private LocalDateTime createTime;

    /** 病人姓名(展示用，关联查询填充) */
    private String patientName;

    /** 医生姓名(展示用，关联查询填充) */
    private String doctorName;
}
