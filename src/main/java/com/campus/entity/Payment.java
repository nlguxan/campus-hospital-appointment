package com.campus.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 缴费单表(t_payment)：病人各种费用(挂号/药费/检查)的缴费主记录。
 */
@Data
public class Payment {

    /** 缴费单ID */
    private Long id;

    /** 病人id */
    private Long patientId;

    /** 类型 挂号/药品/检查 */
    private String payType;

    /** 关联单据id(预约/处方/检查) */
    private Long orderId;

    /** 总金额 */
    private BigDecimal totalAmount;

    /** 状态 待缴费/已缴费/已退款 */
    private String status;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 支付时间 */
    private LocalDateTime payTime;

    /** 病人姓名(展示用，关联查询填充) */
    private String patientName;
}
