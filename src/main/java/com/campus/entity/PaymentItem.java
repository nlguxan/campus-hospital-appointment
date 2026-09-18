package com.campus.entity;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 缴费明细表(t_payment_item)：缴费单中各收费项的明细行。
 */
@Data
public class PaymentItem {

    private Long id;

    private Long paymentId;

    private String itemName;

    private BigDecimal amount;
}
