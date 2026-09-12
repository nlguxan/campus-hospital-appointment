package com.campus.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 预约单表(t_appointment)：病人对某医生某时段的一次预约挂号记录。
 */
@Data
public class Appointment {

    /** 预约单ID */
    private Long id;

    /** 病人id */
    private Long patientId;

    /** 医生id */
    private Long doctorId;

    /** 科室id */
    private Long deptId;

    /** 就诊日期 */
    private LocalDate appointDate;

    /** 就诊时段 */
    private String timeSlot;

    /** 就诊序号 */
    private Integer queueNo;

    /** 挂号费 */
    private BigDecimal regFee;

    /** 状态 已预约/就诊中/已取消/已完成 */
    private String status;

    /** 关联挂号费缴费单状态(展示用，关联查询填充)：待缴费/已缴费/已取消 */
    private String payStatus;

    /** 预约时间 */
    private LocalDateTime createTime;

    /** 取消时间 */
    private LocalDateTime cancelTime;

    /** 病人姓名(展示用，关联查询填充) */
    private String patientName;

    /** 医生姓名(展示用，关联查询填充) */
    private String doctorName;

    /** 科室名称(展示用，关联查询填充) */
    private String deptName;
}
