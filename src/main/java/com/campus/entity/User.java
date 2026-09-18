package com.campus.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户表(t_user)：系统内所有账户(病人/医生/管理员)的登录与身份信息。
 */
@Data
public class User {

    private Long id;

    private String username;

    private String password;

    /** 角色 patient/doctor/admin */
    private String role;

    /** 状态 待审核/正常/冻结 */
    private String status;

    private String realName;

    private String phone;

    private LocalDateTime createTime;

    private LocalDateTime lastLogin;
}
