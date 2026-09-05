package com.campus.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 管理员新增/编辑医生请求参数。
 */
@Data
public class SaveDoctorDTO {

    private Long id;

    /** 医生真实姓名 */
    private String realName;

    /** 新增时必填：登录用户名 */
    private String username;

    /** 新增时必填：登录密码 */
    private String password;

    private Long deptId;

    private String title;

    private String specialty;

    private String intro;

    private BigDecimal regFee;

    private Integer dailyQuota;
}
