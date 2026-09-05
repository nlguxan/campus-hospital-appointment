package com.campus.controller;

import com.campus.common.AuthUtil;
import com.campus.common.Result;
import com.campus.dto.SaveDoctorDTO;
import com.campus.entity.Department;
import com.campus.entity.Doctor;
import com.campus.service.DepartmentService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * 科室与医生控制器：病人/医生端浏览科室医生；管理员增删改查科室与医生。
 * 对应功能点 3-2，同时支持 1-2 的科室医生浏览。
 */
@RestController
@RequestMapping("/api")
public class DepartmentController {

    @Autowired
    private DepartmentService departmentService;

    // ---------- 浏览(登录用户均可) ----------

    @GetMapping("/departments")
    public Result<List<Department>> departments(HttpSession session) {
        AuthUtil.current(session);
        return Result.ok(departmentService.listDepartments());
    }

    @GetMapping("/departments/{deptId}/doctors")
    public Result<List<Doctor>> doctorsByDept(@PathVariable Long deptId, HttpSession session) {
        AuthUtil.current(session);
        return Result.ok(departmentService.listDoctorsByDept(deptId));
    }

    @GetMapping("/doctors")
    public Result<List<Doctor>> doctors(HttpSession session) {
        AuthUtil.current(session);
        return Result.ok(departmentService.listDoctors());
    }

    @GetMapping("/doctors/{id}")
    public Result<Doctor> doctor(@PathVariable Long id, HttpSession session) {
        AuthUtil.current(session);
        return Result.ok(departmentService.getDoctor(id));
    }

    // ---------- 管理员：科室管理 ----------

    @PostMapping("/admin/departments")
    public Result<Void> saveDepartment(@RequestBody Department department, HttpSession session) {
        AuthUtil.requireAdmin(session);
        departmentService.saveDepartment(department);
        return Result.ok();
    }

    @DeleteMapping("/admin/departments/{id}")
    public Result<Void> deleteDepartment(@PathVariable Long id, HttpSession session) {
        AuthUtil.requireAdmin(session);
        departmentService.deleteDepartment(id);
        return Result.ok();
    }

    // ---------- 管理员：医生管理 ----------

    @PostMapping("/admin/doctors")
    public Result<Void> saveDoctor(@RequestBody SaveDoctorDTO dto, HttpSession session) {
        AuthUtil.requireAdmin(session);
        Doctor doctor = new Doctor();
        doctor.setId(dto.getId());
        doctor.setRealName(dto.getRealName());
        doctor.setDeptId(dto.getDeptId());
        doctor.setTitle(dto.getTitle());
        doctor.setSpecialty(dto.getSpecialty());
        doctor.setIntro(dto.getIntro());
        doctor.setRegFee(dto.getRegFee() == null ? BigDecimal.ZERO : dto.getRegFee());
        doctor.setDailyQuota(dto.getDailyQuota() == null ? 30 : dto.getDailyQuota());
        departmentService.saveDoctor(doctor, dto.getUsername(), dto.getPassword());
        return Result.ok();
    }

    @DeleteMapping("/admin/doctors/{id}")
    public Result<Void> deleteDoctor(@PathVariable Long id, HttpSession session) {
        AuthUtil.requireAdmin(session);
        departmentService.deleteDoctor(id);
        return Result.ok();
    }
}
