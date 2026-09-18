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

    /** 医生真实姓名(展示用，关联查询填充) */
    private String realName;

    /** 医生账户状态(展示用，关联查询填充)：正常/冻结 */
    private String userStatus;

    /** 科室名称(展示用，关联查询填充) */
    private String deptName;
}
