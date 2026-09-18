package com.campus.entity;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 处方明细表(t_prescription_item)：处方中所开各药品的明细行。
 */
@Data
public class PrescriptionItem {

    private Long id;

    private Long prescriptionId;

    private Long medicineId;

    private Integer quantity;

    private String usage;

    private BigDecimal price;

    private BigDecimal amount;

    /** 药品名称(展示用，关联查询填充) */
    private String medicineName;
}
