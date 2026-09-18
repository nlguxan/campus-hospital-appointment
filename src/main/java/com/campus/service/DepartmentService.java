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
        if (department.getLocation() == null || department.getLocation().isBlank()) {
            throw new BizException("科室地址不能为空");
        }
        Department exist = departmentMapper.selectByName(department.getName().trim());
        if (exist != null && (department.getId() == null || !exist.getId().equals(department.getId()))) {
            throw new BizException("科室名称已存在");
        }
        department.setName(department.getName().trim());
        department.setLocation(department.getLocation().trim());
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

    /** 新增医生：由管理员创建医生账户(无需审核)并关联科室；编辑医生：更新档案并同步姓名 */
    @Transactional
    public void saveDoctor(Doctor doctor, String username, String password) {
        if (doctor.getDeptId() == null) {
            throw new BizException("请选择所属科室");
        }
        // 挂号费必填且大于0
        if (doctor.getRegFee() == null || doctor.getRegFee().signum() <= 0) {
            throw new BizException("请填写挂号费，且必须大于0");
        }
        // 每日可约号源上限必填且大于0
        if (doctor.getDailyQuota() == null || doctor.getDailyQuota() <= 0) {
            throw new BizException("请填写每日可约号源上限，且必须大于0");
        }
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
            doctorMapper.insert(doctor);
        } else {
            Doctor existing = doctorMapper.selectById(doctor.getId());
            if (existing == null) {
                throw new BizException("医生不存在");
            }
            doctorMapper.update(doctor);
            // 同步真实姓名到用户表(否则编辑"医生姓名"不生效)
            if (doctor.getRealName() != null && !doctor.getRealName().isBlank()) {
                userMapper.updateRealName(existing.getUserId(), doctor.getRealName().trim());
            }
        }
    }

    public void deleteDoctor(Long id) {
        if (doctorMapper.selectById(id) == null) {
            throw new BizException("医生不存在");
        }
        doctorMapper.delete(id);
    }
}
