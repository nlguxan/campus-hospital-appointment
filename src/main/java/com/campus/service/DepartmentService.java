package com.campus.service;

import com.campus.common.BizException;
import com.campus.common.Constants;
import com.campus.common.PasswordUtil;
import com.campus.entity.Department;
import com.campus.entity.Doctor;
import com.campus.entity.User;
import com.campus.mapper.DepartmentMapper;
import com.campus.mapper.DoctorMapper;
import com.campus.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 基础资料服务：科室管理与医生档案管理，管理员增删改查。
 * 对应功能点 3-2；同时为病人挂号(1-2)提供科室与医生浏览。
 */
@Service
public class DepartmentService {

    @Autowired
    private DepartmentMapper departmentMapper;

    @Autowired
    private DoctorMapper doctorMapper;

    @Autowired
    private UserMapper userMapper;

    // ================= 科室 =================

    public List<Department> listDepartments() {
        return departmentMapper.selectAll();
    }

    public Department getDepartment(Long id) {
        return departmentMapper.selectById(id);
    }

    @Transactional
    public void saveDepartment(Department department) {
        if (department.getName() == null || department.getName().isBlank()) {
            throw new BizException("科室名称不能为空");
        }
        Department exist = departmentMapper.selectByName(department.getName().trim());
        if (exist != null && (department.getId() == null || !exist.getId().equals(department.getId()))) {
            throw new BizException("科室名称已存在");
        }
        department.setName(department.getName().trim());
        if (department.getId() == null) {
            departmentMapper.insert(department);
        } else {
            departmentMapper.update(department);
        }
    }

    public void deleteDepartment(Long id) {
        if (doctorMapper.countByDept(id) > 0) {
            throw new BizException("科室下仍有医生，不可删除");
        }
        departmentMapper.delete(id);
    }

    // ================= 医生 =================

    public List<Doctor> listDoctors() {
        return doctorMapper.selectAll();
    }

    public List<Doctor> listDoctorsByDept(Long deptId) {
        return doctorMapper.selectByDept(deptId);
    }

    public Doctor getDoctor(Long id) {
        return doctorMapper.selectById(id);
    }

    /** 新增医生：由管理员创建医生账户(无需审核)并关联科室；编辑医生：仅更新档案 */
    @Transactional
    public void saveDoctor(Doctor doctor, String username, String password) {
        if (doctor.getId() == null) {
            if (username == null || username.isBlank()) {
                throw new BizException("用户名不能为空");
            }
            if (userMapper.selectByUsername(username.trim()) != null) {
                throw new BizException("用户名已存在");
            }
            User user = new User();
            user.setUsername(username.trim());
            user.setPassword(PasswordUtil.hash(password == null ? "doctor123" : password));
            user.setRole(Constants.ROLE_DOCTOR);
            user.setStatus(Constants.USER_NORMAL);
            user.setRealName(doctor.getRealName() != null && !doctor.getRealName().isBlank()
                    ? doctor.getRealName() : doctor.getTitle());
            user.setPhone("13700000000");
            userMapper.insert(user);
            doctor.setUserId(user.getId());
            if (doctor.getRegFee() == null) {
                doctor.setRegFee(java.math.BigDecimal.ZERO);
            }
            if (doctor.getDailyQuota() == null) {
                doctor.setDailyQuota(30);
            }
            doctorMapper.insert(doctor);
        } else {
            doctorMapper.update(doctor);
        }
    }

    public void deleteDoctor(Long id) {
        if (doctorMapper.selectById(id) == null) {
            throw new BizException("医生不存在");
        }
        doctorMapper.delete(id);
    }
}
