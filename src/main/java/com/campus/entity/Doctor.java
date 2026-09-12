package com.campus.entity;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 医生信息表(t_doctor)：门诊服务提供者，关联科室。
 */
@Data
public class Doctor {

    /** 医生ID */
    private Long id;

    /** 关联用户id */
    private Long userId;

    /** 所属科室id */
    private Long deptId;

    /** 职称 */
    private String title;

    /** 擅长 */
    private String specialty;

    /** 简介 */
    private String intro;

    /** 挂号费 */
    private BigDecimal regFee;

    /** 每日可约号源上限 */
    private Integer dailyQuota;

    /** 医生真实姓名(展示用，关联查询填充) */
    private String realName;

    /** 医生账户状态(展示用，关联查询填充)：正常/冻结 */
    private String userStatus;

    /** 科室名称(展示用，关联查询填充) */
    private String deptName;
}
