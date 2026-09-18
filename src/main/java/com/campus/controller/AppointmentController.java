package com.campus.controller;

import com.campus.common.AuthUtil;
import com.campus.common.Result;
import com.campus.dto.CreateAppointmentDTO;
import com.campus.dto.StatisticsVO;
import com.campus.dto.UserVO;
import com.campus.entity.Appointment;
import com.campus.entity.Visit;
import com.campus.service.AppointmentService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 预约挂号控制器：病人预约/取消/我的预约；管理员组合查询。
 */
@RestController
@RequestMapping("/api")
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentService;

    @PostMapping("/appointments")
    public Result<Appointment> book(@RequestBody CreateAppointmentDTO dto, HttpSession session) {
        UserVO user = AuthUtil.requirePatient(session);
        if (!"正常".equals(user.getStatus())) {
            return Result.fail("账户状态异常，无法预约");
        }
        return Result.ok(appointmentService.book(user.getPatientId(), dto));
    }

    @GetMapping("/appointments/my")
    public Result<List<Appointment>> myAppointments(HttpSession session) {
        UserVO user = AuthUtil.requirePatient(session);
        return Result.ok(appointmentService.listMyAppointments(user.getPatientId()));
    }

    @PostMapping("/appointments/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id, HttpSession session) {
        UserVO user = AuthUtil.requirePatient(session);
        appointmentService.cancel(id, user.getPatientId());
        return Result.ok();
    }

    // ---------- 管理员：组合查询预约单 ----------

    @GetMapping("/admin/appointments")
    public Result<List<Appointment>> query(@RequestParam(required = false) LocalDate date,
                                           @RequestParam(required = false) Long deptId,
                                           @RequestParam(required = false) Long doctorId,
                                           @RequestParam(required = false) Long patientId,
                                           @RequestParam(required = false) String status,
                                           HttpSession session) {
        AuthUtil.requireAdmin(session);
        return Result.ok(appointmentService.queryRecords(date, deptId, doctorId, patientId, status));
    }

    /** 管理员：就诊记录查询 */
    @GetMapping("/admin/visits")
    public Result<List<Visit>> queryVisits(@RequestParam(required = false) LocalDate date,
                                          @RequestParam(required = false) Long doctorId,
                                          @RequestParam(required = false) Long patientId,
                                          @RequestParam(required = false) String status,
                                          HttpSession session) {
        AuthUtil.requireAdmin(session);
        return Result.ok(appointmentService.queryVisits(date, doctorId, patientId, status));
    }

    /** 管理员：统计报表 */
    @GetMapping("/admin/statistics")
    public Result<StatisticsVO> statistics(HttpSession session) {
        AuthUtil.requireAdmin(session);
        return Result.ok(appointmentService.statistics());
    }
}
