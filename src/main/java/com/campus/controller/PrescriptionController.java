package com.campus.controller;

import com.campus.common.AuthUtil;
import com.campus.common.Result;
import com.campus.dto.CreatePrescriptionDTO;
import com.campus.dto.UserVO;
import com.campus.entity.Medicine;
import com.campus.entity.Prescription;
import com.campus.entity.PrescriptionItem;
import com.campus.service.PrescriptionService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 处方开具控制器：医生检索药品、提交处方；病人查看自己的处方。
 */
@RestController
@RequestMapping("/api")
public class PrescriptionController {

    @Autowired
    private PrescriptionService prescriptionService;

    @GetMapping("/doctor/medicines")
    public Result<List<Medicine>> medicineList(HttpSession session) {
        AuthUtil.requireDoctor(session);
        return Result.ok(prescriptionService.listInUse());
    }

    @PostMapping("/prescriptions")
    public Result<Prescription> create(@RequestBody CreatePrescriptionDTO dto, HttpSession session) {
        UserVO user = AuthUtil.requireDoctor(session);
        return Result.ok(prescriptionService.create(user.getDoctorId(), dto));
    }

    @GetMapping("/prescriptions/{id}/items")
    public Result<List<PrescriptionItem>> items(@PathVariable Long id, HttpSession session) {
        AuthUtil.current(session);
        return Result.ok(prescriptionService.listItems(id));
    }

    /** 病人我的处方 */
    @GetMapping("/patient/prescriptions")
    public Result<List<Prescription>> myPrescriptions(HttpSession session) {
        UserVO user = AuthUtil.requirePatient(session);
        return Result.ok(prescriptionService.listByPatient(user.getPatientId()));
    }
}
