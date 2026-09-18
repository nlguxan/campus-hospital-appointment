package com.campus.controller;

import com.campus.common.AuthUtil;
import com.campus.common.BizException;
import com.campus.common.Result;
import com.campus.dto.UserVO;
import com.campus.entity.CheckReport;
import com.campus.entity.MedicalRecord;
import com.campus.entity.Patient;
import com.campus.entity.Visit;
import com.campus.service.MedicalRecordService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 就诊与病历控制器：医生病历录入/检查项目；病人病历与检查报告查询。
 */
@RestController
@RequestMapping("/api")
public class MedicalRecordController {

    @Autowired
    private MedicalRecordService medicalRecordService;

    // ---------- 医生端 ----------

    @GetMapping("/doctor/visit/{visitId}")
    public Result<Visit> visit(@PathVariable Long visitId, HttpSession session) {
        AuthUtil.requireDoctor(session);
        return Result.ok(medicalRecordService.getVisit(visitId));
    }

    @GetMapping("/doctor/visit/{visitId}/reports")
    public Result<List<CheckReport>> visitReports(@PathVariable Long visitId, HttpSession session) {
        AuthUtil.requireDoctor(session);
        return Result.ok(medicalRecordService.listReportsByVisit(visitId));
    }

    @GetMapping("/doctor/patient/{patientId}")
    public Result<Patient> patient(@PathVariable Long patientId, HttpSession session) {
        AuthUtil.requireDoctor(session);
        return Result.ok(medicalRecordService.getPatient(patientId));
    }

    /** 医生查看该病人的历史就诊记录，用于病历录入页展示"既往病史" */
    @GetMapping("/doctor/patient/{patientId}/visits")
    public Result<List<Visit>> patientVisits(@PathVariable Long patientId, HttpSession session) {
        AuthUtil.requireDoctor(session);
        return Result.ok(medicalRecordService.listVisits(patientId));
    }

    @PostMapping("/doctor/visit/{visitId}/diagnosis")
    public Result<Void> saveDiagnosis(@PathVariable Long visitId, @RequestBody Map<String, String> body, HttpSession session) {
        AuthUtil.requireDoctor(session);
        medicalRecordService.saveDiagnosis(visitId, body.get("complaints"), body.get("diagnosis"));
        return Result.ok();
    }

    @PostMapping("/doctor/visit/{visitId}/record")
    public Result<MedicalRecord> saveRecord(@PathVariable Long visitId, @RequestBody Map<String, String> body, HttpSession session) {
        AuthUtil.requireDoctor(session);
        MedicalRecord record = medicalRecordService.saveRecord(
                visitId, body.get("medicalHistory"), body.get("checkAdvice"),
                body.get("treatment"), body.get("content"));
        return Result.ok(record);
    }

    @PostMapping("/doctor/visit/{visitId}/check")
    public Result<CheckReport> openCheckItem(@PathVariable Long visitId, @RequestBody Map<String, Object> body, HttpSession session) {
        AuthUtil.requireDoctor(session);
        String itemName = (String) body.get("itemName");
        // 费用可为空(前端输入框留空会传空字符串)，为空时按服务端默认值处理；非数字则给出明确提示
        BigDecimal fee = null;
        Object rawFee = body.get("fee");
        if (rawFee != null && !rawFee.toString().isBlank()) {
            try {
                fee = new BigDecimal(rawFee.toString().trim());
            } catch (NumberFormatException e) {
                throw new BizException("检查费用格式不正确");
            }
        }
        return Result.ok(medicalRecordService.openCheckItem(visitId, itemName, fee));
    }

    @PostMapping("/doctor/check/{reportId}/result")
    public Result<Void> recordResult(@PathVariable Long reportId, @RequestBody Map<String, String> body, HttpSession session) {
        AuthUtil.requireDoctor(session);
        medicalRecordService.recordCheckResult(reportId, body.get("result"));
        return Result.ok();
    }

    @PostMapping("/doctor/visit/{visitId}/finish")
    public Result<Void> finishVisit(@PathVariable Long visitId, HttpSession session) {
        AuthUtil.requireDoctor(session);
        medicalRecordService.finishVisit(visitId);
        return Result.ok();
    }

    // ---------- 病人端：病历与报告查询 ----------

    @GetMapping("/patient/visits")
    public Result<List<Visit>> myVisits(HttpSession session) {
        UserVO user = AuthUtil.requirePatient(session);
        return Result.ok(medicalRecordService.listVisits(user.getPatientId()));
    }

    @GetMapping("/patient/records")
    public Result<List<MedicalRecord>> myRecords(HttpSession session) {
        UserVO user = AuthUtil.requirePatient(session);
        return Result.ok(medicalRecordService.listRecords(user.getPatientId()));
    }

    @GetMapping("/patient/reports")
    public Result<List<CheckReport>> myReports(HttpSession session) {
        UserVO user = AuthUtil.requirePatient(session);
        return Result.ok(medicalRecordService.listCheckReports(user.getPatientId()));
    }
}
