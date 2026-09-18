package com.campus.controller;

import com.campus.common.AuthUtil;
import com.campus.common.Result;
import com.campus.dto.UserVO;
import com.campus.entity.Appointment;
import com.campus.entity.Visit;
import com.campus.service.ReceptionService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 医生接诊叫号控制器：候诊队列、叫号、过号处理。
 */
@RestController
@RequestMapping("/api/doctor")
public class ReceptionController {

    @Autowired
    private ReceptionService receptionService;

    @GetMapping("/queue")
    public Result<List<Appointment>> queue(HttpSession session) {
        UserVO user = AuthUtil.requireDoctor(session);
        return Result.ok(receptionService.getQueue(user.getDoctorId()));
    }

    @PostMapping("/call/{appointmentId}")
    public Result<Visit> call(@PathVariable Long appointmentId, HttpSession session) {
        UserVO user = AuthUtil.requireDoctor(session);
        return Result.ok(receptionService.callNumber(user.getDoctorId(), appointmentId));
    }

    @PostMapping("/noshow/{appointmentId}")
    public Result<Void> noShow(@PathVariable Long appointmentId, HttpSession session) {
        UserVO user = AuthUtil.requireDoctor(session);
        receptionService.markNoShow(user.getDoctorId(), appointmentId);
        return Result.ok();
    }
}
