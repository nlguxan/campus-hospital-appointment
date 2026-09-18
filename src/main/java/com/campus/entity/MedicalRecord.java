package com.campus.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 电子病历表(t_medical_record)：医生为某次就诊填写的病历内容。
 */
@Data
public class MedicalRecord {

    private Long id;

    private Long visitId;

    private String medicalHistory;

    private String checkAdvice;

    private String treatment;

    private String content;

    private LocalDateTime createTime;
}
