package com.campus.entity;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 缴费明细表(t_payment_item)：缴费单中各收费项的明细行。
 */
@Data
public class PaymentItem {

    /** 明细ID */
    private Long id;

    /** 缴费单id */
    private Long paymentId;

    /** 收费项 */
    private String itemName;

    /** 金额 */
    private BigDecimal amount;
}
