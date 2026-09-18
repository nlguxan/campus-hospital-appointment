package com.campus.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 就诊记录表(t_visit)：医生叫号后形成的一次就诊过程记录。
 */
@Data
public class Visit {

    private Long id;

    private Long appointmentId;

    private Long patientId;

    private Long doctorId;

    private LocalDateTime visitTime;

    /** 状态 就诊中/已完成 */
    private String status;

    private String complaints;

    private String diagnosis;

    /** 病人姓名(展示用，关联查询填充) */
    private String patientName;

    /** 医生姓名(展示用，关联查询填充) */
    private String doctorName;
}
