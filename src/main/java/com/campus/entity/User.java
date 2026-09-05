package com.campus.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户表(t_user)：系统内所有账户(病人/医生/管理员)的登录与身份信息。
 */
@Data
public class User {

    /** 用户ID */
    private Long id;

    /** 用户名(唯一) */
    private String username;

    /** 密码(加密) */
    private String password;

    /** 角色 patient/doctor/admin */
    private String role;

    /** 状态 待审核/正常/冻结 */
    private String status;

    /** 真实姓名 */
    private String realName;

    /** 手机号 */
    private String phone;

    /** 注册时间 */
    private LocalDateTime createTime;

    /** 最后登录时间 */
    private LocalDateTime lastLogin;
}
