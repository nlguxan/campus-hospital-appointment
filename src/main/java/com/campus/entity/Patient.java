package com.campus.entity;

import lombok.Data;

/**
 * 病人信息表(t_patient)：预约服务的消费者个人信息。
 */
@Data
public class Patient {

    /** 病人ID */
    private Long id;

    /** 关联用户id */
    private Long userId;

    /** 身份证号 */
    private String idCard;

    /** 性别 */
    private String gender;

    /** 年龄 */
    private Integer age;

    /** 住址 */
    private String address;

    /** 过敏史 */
    private String allergy;
}
