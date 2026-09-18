package com.campus.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 缴费单表(t_payment)：病人各种费用(挂号/药费/检查)的缴费主记录。
 */
@Data
public class Payment {

    private Long id;

    private Long patientId;

    /** 类型 挂号/药品/检查 */
    private String payType;

    /** 关联单据id(预约/处方/检查) */
    private Long orderId;

    private BigDecimal totalAmount;

    /** 状态 待缴费/已缴费/已取消 */
    private String status;

    private LocalDateTime createTime;

    private LocalDateTime payTime;

    private String patientName;
}
