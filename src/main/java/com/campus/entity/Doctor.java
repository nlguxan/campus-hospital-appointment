package com.campus.entity;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 医生信息表(t_doctor)：门诊服务提供者，关联科室。
 */
@Data
public class Doctor {

    private Long id;

    private Long userId;

    private Long deptId;

    private String title;

    private String specialty;

    private String intro;

    private BigDecimal regFee;

    private Integer dailyQuota;

    private String realName;

    private String userStatus;

    private String deptName;
}
