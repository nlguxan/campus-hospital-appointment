package com.campus.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 检查报告表(t_check_report)：就诊过程中开具的检查项目及其结果。
 */
@Data
public class CheckReport {

    private Long id;

    private Long visitId;

    private Long patientId;

    private Long doctorId;

    private String itemName;

    private String result;

    /** 状态 待出/已出 */
    private String status;

    private LocalDateTime createTime;

    private String patientName;

    private String doctorName;
}
