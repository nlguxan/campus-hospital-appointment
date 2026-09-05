package com.campus.entity;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 物资表(t_material)：医用耗材/设备等主数据。
 */
@Data
public class Material {

    /** 物资ID */
    private Long id;

    /** 物资名称(唯一) */
    private String name;

    /** 类别 耗材/设备 */
    private String category;

    /** 规格 */
    private String spec;

    /** 单位 */
    private String unit;

    /** 数量 */
    private Integer quantity;

    /** 单价 */
    private BigDecimal price;
}
