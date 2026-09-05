package com.campus.entity;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 处方明细表(t_prescription_item)：处方中所开各药品的明细行。
 */
@Data
public class PrescriptionItem {

    /** 明细ID */
    private Long id;

    /** 处方id */
    private Long prescriptionId;

    /** 药品id */
    private Long medicineId;

    /** 数量 */
    private Integer quantity;

    /** 用法用量 */
    private String usage;

    /** 单价 */
    private BigDecimal price;

    /** 金额 */
    private BigDecimal amount;

    /** 药品名称(展示用，关联查询填充) */
    private String medicineName;
}
