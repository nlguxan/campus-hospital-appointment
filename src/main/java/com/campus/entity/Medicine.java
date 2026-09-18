package com.campus.entity;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 药品表(t_medicine)：医院药品主数据(含库存、价格)。
 */
@Data
public class Medicine {

    private Long id;

    private String name;

    private String spec;

    private String unit;

    private BigDecimal price;

    private Integer stock;

    /** 状态 在用/停用 */
    private String status;
}
