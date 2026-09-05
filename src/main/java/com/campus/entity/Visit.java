package com.campus.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 就诊记录表(t_visit)：医生叫号后形成的一次就诊过程记录。
 */
@Data
public class Visit {

    /** 就诊记录ID */
    private Long id;

    /** 预约单id */
    private Long appointmentId;

    /** 病人id */
    private Long patientId;

    /** 医生id */
    private Long doctorId;

    /** 就诊时间 */
    private LocalDateTime visitTime;

    /** 状态 就诊中/已完成 */
    private String status;

    /** 症状 */
    private String complaints;

    /** 诊断 */
    private String diagnosis;

    /** 病人姓名(展示用，关联查询填充) */
    private String patientName;

    /** 医生姓名(展示用，关联查询填充) */
    private String doctorName;
}
