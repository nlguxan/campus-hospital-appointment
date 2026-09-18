package com.campus.entity;

import lombok.Data;

/**
 * 病人信息表(t_patient)：预约服务的消费者个人信息。
 */
@Data
public class Patient {

    private Long id;

    private Long userId;

    private String idCard;

    private String gender;

    private Integer age;

    private String allergy;
}
