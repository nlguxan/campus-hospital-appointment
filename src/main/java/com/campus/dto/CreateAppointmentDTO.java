package com.campus.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * 病人预约挂号请求参数。
 */
@Data
public class CreateAppointmentDTO {

    private Long doctorId;

    private LocalDate appointDate;

    private String timeSlot;
}
