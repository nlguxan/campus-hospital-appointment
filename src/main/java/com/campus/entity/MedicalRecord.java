package com.campus.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 电子病历表(t_medical_record)：医生为某次就诊填写的病历内容。
 */
@Data
public class MedicalRecord {

    /** 病历ID */
    private Long id;

    /** 就诊记录id */
    private Long visitId;

    /** 现病史 */
    private String medicalHistory;

    /** 检查建议 */
    private String checkAdvice;

    /** 医嘱 */
    private String treatment;

    /** 病历内容 */
    private String content;

    /** 创建时间 */
    private LocalDateTime createTime;
}
