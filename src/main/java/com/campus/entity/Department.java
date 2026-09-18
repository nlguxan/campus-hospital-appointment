package com.campus.entity;

import lombok.Data;

/**
 * 科室表(t_department)：医院科室组织(内科、外科等)。
 */
@Data
public class Department {

    private Long id;

    private String name;

    private String location;

    private String description;
}
