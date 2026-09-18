package com.campus.controller;

import com.campus.common.AuthUtil;
import com.campus.common.Result;
import com.campus.entity.Material;
import com.campus.entity.Medicine;
import com.campus.service.MedicineService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 药品与物资管理控制器：管理员维护药品/物资数据与库存。
 */
@RestController
@RequestMapping("/api")
public class MedicineController {

    @Autowired
    private MedicineService medicineService;

    // ---------- 药品 ----------

    @GetMapping("/medicines")
    public Result<List<Medicine>> medicines(HttpSession session) {
        AuthUtil.requireAdmin(session);
        return Result.ok(medicineService.listMedicines());
    }

    @PostMapping("/admin/medicines")
    public Result<Void> saveMedicine(@RequestBody Medicine medicine, HttpSession session) {
        AuthUtil.requireAdmin(session);
        medicineService.saveMedicine(medicine);
        return Result.ok();
    }

    @DeleteMapping("/admin/medicines/{id}")
    public Result<Void> deleteMedicine(@PathVariable Long id, HttpSession session) {
        AuthUtil.requireAdmin(session);
        medicineService.deleteMedicine(id);
        return Result.ok();
    }

    /** 补充库存 */
    @PostMapping("/admin/medicines/{id}/stock")
    public Result<Void> addStock(@PathVariable Long id, @RequestBody Map<String, Integer> body, HttpSession session) {
        AuthUtil.requireAdmin(session);
        medicineService.addStock(id, body.get("quantity"));
        return Result.ok();
    }

    // ---------- 物资 ----------

    @GetMapping("/materials")
    public Result<List<Material>> materials(HttpSession session) {
        AuthUtil.requireAdmin(session);
        return Result.ok(medicineService.listMaterials());
    }

    @PostMapping("/admin/materials")
    public Result<Void> saveMaterial(@RequestBody Material material, HttpSession session) {
        AuthUtil.requireAdmin(session);
        medicineService.saveMaterial(material);
        return Result.ok();
    }

    @DeleteMapping("/admin/materials/{id}")
    public Result<Void> deleteMaterial(@PathVariable Long id, HttpSession session) {
        AuthUtil.requireAdmin(session);
        medicineService.deleteMaterial(id);
        return Result.ok();
    }
}
