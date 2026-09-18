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

    private Long id;

    private Long patientId;

    private Long doctorId;

    private Long deptId;

    private LocalDate appointDate;

    private String timeSlot;

    private Integer queueNo;

    private BigDecimal regFee;

    /** 状态 已预约/就诊中/已取消/已完成 */
    private String status;

    /** 关联挂号费缴费单状态(展示用，关联查询填充)：待缴费/已缴费/已取消 */
    private String payStatus;

    private LocalDateTime createTime;

    private LocalDateTime cancelTime;

    /** 病人姓名(展示用，关联查询填充) */
    private String patientName;

    /** 医生姓名(展示用，关联查询填充) */
    private String doctorName;

    /** 科室名称(展示用，关联查询填充) */
    private String deptName;
}
