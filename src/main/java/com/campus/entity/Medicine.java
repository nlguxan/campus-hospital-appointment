package com.campus.entity;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 药品表(t_medicine)：医院药品主数据(含库存、价格)。
 */
@Data
public class Medicine {

    /** 药品ID */
    private Long id;

    /** 药品名称(唯一) */
    private String name;

    /** 规格 */
    private String spec;

    /** 单位 */
    private String unit;

    /** 单价 */
    private BigDecimal price;

    /** 库存 */
    private Integer stock;

    /** 状态 在用/停用 */
    private String status;
}
