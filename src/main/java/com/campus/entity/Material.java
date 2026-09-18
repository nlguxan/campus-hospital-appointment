package com.campus.entity;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 物资表(t_material)：医用耗材/设备等主数据。
 */
@Data
public class Material {

    private Long id;

    private String name;

    /** 类别 耗材/设备 */
    private String category;

    private String spec;

    private String unit;

    private Integer quantity;

    private BigDecimal price;
}
