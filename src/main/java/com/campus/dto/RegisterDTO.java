package com.campus.dto;

import lombok.Data;

/**
 * 病人注册请求参数。
 */
@Data
public class RegisterDTO {

    private String username;

    private String password;

    private String confirmPassword;

    private String realName;

    private String gender;

    private Integer age;

    private String idCard;

    private String phone;

    private String address;

    private String allergy;
}
