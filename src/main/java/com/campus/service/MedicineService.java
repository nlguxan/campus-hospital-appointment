package com.campus.service;

import com.campus.common.BizException;
import com.campus.common.Constants;
import com.campus.entity.Material;
import com.campus.entity.Medicine;
import com.campus.mapper.MaterialMapper;
import com.campus.mapper.MedicineMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 药品与物资管理服务：药品/物资增删改查、库存补充，为医生开方提供药品基础数据。
 * 对应功能点 3-4。
 */
@Service
public class MedicineService {

    @Autowired
    private MedicineMapper medicineMapper;

    @Autowired
    private MaterialMapper materialMapper;

    // ================= 药品 =================

    public List<Medicine> listMedicines() {
        return medicineMapper.selectAll();
    }

    public List<Medicine> listInUse() {
        return medicineMapper.selectInUse();
    }

    @Transactional
    public void saveMedicine(Medicine medicine) {
        if (medicine.getName() == null || medicine.getName().isBlank()) {
            throw new BizException("药品名称不能为空");
        }
        Medicine exist = medicineMapper.selectByName(medicine.getName().trim());
        if (exist != null && (medicine.getId() == null || !exist.getId().equals(medicine.getId()))) {
            throw new BizException("药品名称已存在");
        }
        medicine.setName(medicine.getName().trim());
        if (medicine.getStatus() == null) {
            medicine.setStatus(Constants.MEDICINE_ON);
        }
        if (medicine.getStock() == null) {
            medicine.setStock(0);
        }
        if (medicine.getId() == null) {
            medicineMapper.insert(medicine);
        } else {
            medicineMapper.update(medicine);
        }
    }

    public void deleteMedicine(Long id) {
        if (medicineMapper.selectById(id) == null) {
            throw new BizException("药品不存在");
        }
        medicineMapper.delete(id);
    }

    /** 管理员补充药品库存 */
    public void addStock(Long medicineId, Integer qty) {
        if (qty == null || qty <= 0) {
            throw new BizException("入库数量必须大于0");
        }
        if (medicineMapper.selectById(medicineId) == null) {
            throw new BizException("药品不存在");
        }
        medicineMapper.updateStock(medicineId, qty);
    }

    // ================= 物资 =================

    public List<Material> listMaterials() {
        return materialMapper.selectAll();
    }

    @Transactional
    public void saveMaterial(Material material) {
        if (material.getName() == null || material.getName().isBlank()) {
            throw new BizException("物资名称不能为空");
        }
        Material exist = materialMapper.selectByName(material.getName().trim());
        if (exist != null && (material.getId() == null || !exist.getId().equals(material.getId()))) {
            throw new BizException("物资名称已存在");
        }
        material.setName(material.getName().trim());
        if (material.getId() == null) {
            materialMapper.insert(material);
        } else {
            materialMapper.update(material);
        }
    }

    public void deleteMaterial(Long id) {
        if (materialMapper.selectById(id) == null) {
            throw new BizException("物资不存在");
        }
        materialMapper.delete(id);
    }
}
