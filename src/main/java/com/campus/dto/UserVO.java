package com.campus.dto;

import lombok.Data;

/**
 * 登录后返回给前端的用户信息(不含密码)，附带了角色对应的业务id。
 */
@Data
public class UserVO {

    private Long id;

    private String username;

    private String realName;

    private String role;

    private String status;

    private String phone;

    /** 病人角色对应的病人档案id */
    private Long patientId;

    /** 医生角色对应的医生档案id */
    private Long doctorId;

    /** 医生角色所属科室id */
    private Long deptId;
}
