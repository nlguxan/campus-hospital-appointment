package com.campus.entity;

import lombok.Data;

/**
 * 科室表(t_department)：医院科室组织(内科、外科等)。
 */
@Data
public class Department {

    /** 科室ID */
    private Long id;

    /** 科室名称(唯一) */
    private String name;

    /** 位置 */
    private String location;

    /** 简介 */
    private String description;
}
