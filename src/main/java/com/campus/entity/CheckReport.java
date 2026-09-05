package com.campus.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 检查报告表(t_check_report)：就诊过程中开具的检查项目及其结果。
 */
@Data
public class CheckReport {

    /** 报告ID */
    private Long id;

    /** 就诊记录id */
    private Long visitId;

    /** 病人id */
    private Long patientId;

    /** 开具医生id */
    private Long doctorId;

    /** 检查项目 */
    private String itemName;

    /** 检查结果 */
    private String result;

    /** 状态 待出/已出 */
    private String status;

    /** 报告生成时间 */
    private LocalDateTime createTime;

    /** 病人姓名(展示用，关联查询填充) */
    private String patientName;

    /** 医生姓名(展示用，关联查询填充) */
    private String doctorName;
}
