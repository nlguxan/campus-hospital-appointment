package com.campus.service;

import com.campus.common.BizException;
import com.campus.common.Constants;
import com.campus.common.PasswordUtil;
import com.campus.dto.LoginDTO;
import com.campus.dto.RegisterDTO;
import com.campus.dto.UserVO;
import com.campus.entity.Doctor;
import com.campus.entity.Patient;
import com.campus.entity.User;
import com.campus.mapper.DoctorMapper;
import com.campus.mapper.PatientMapper;
import com.campus.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 账户管理服务：病人注册登录、管理员审核与账户管理。
 */
@Service
public class AccountService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PatientMapper patientMapper;

    @Autowired
    private DoctorMapper doctorMapper;

    /** 登录认证：校验用户名密码，记录登录时间，返回不含密码的用户信息 */
    public UserVO login(LoginDTO dto) {
        if (dto.getUsername() == null || dto.getUsername().isBlank()
                || dto.getPassword() == null || dto.getPassword().isBlank()) {
            throw new BizException("用户名或密码不能为空");
        }
        User user = userMapper.selectByUsername(dto.getUsername().trim());
        if (user == null || !PasswordUtil.matches(dto.getPassword(), user.getPassword())) {
            throw new BizException("用户名或密码错误");
        }
        if (Constants.USER_FROZEN.equals(user.getStatus())) {
            throw new BizException("账户已被冻结，请联系管理员");
        }
        userMapper.updateLastLogin(user.getId(), LocalDateTime.now());
        return buildUserVO(user);
    }

    /** 病人注册：校验字段 → 创建"待审核"账户与病人档案 */
    @Transactional
    public void register(RegisterDTO dto) {
        validateRegister(dto);
        User exist = userMapper.selectByUsername(dto.getUsername().trim());
        if (exist != null) {
            throw new BizException("用户名已存在");
        }
        User user = new User();
        user.setUsername(dto.getUsername().trim());
        user.setPassword(PasswordUtil.hash(dto.getPassword()));
        user.setRole(Constants.ROLE_PATIENT);
        user.setStatus(Constants.USER_PENDING);
        user.setRealName(dto.getRealName());
        user.setPhone(dto.getPhone());
        userMapper.insert(user);

        Patient patient = new Patient();
        patient.setUserId(user.getId());
        patient.setIdCard(dto.getIdCard());
        patient.setGender(dto.getGender());
        patient.setAge(dto.getAge());
        patient.setAllergy(dto.getAllergy());
        patientMapper.insert(patient);
    }

    private void validateRegister(RegisterDTO dto) {
        if (dto.getUsername() == null || dto.getRealName() == null || dto.getPhone() == null) {
            throw new BizException("用户名、姓名、手机号不能为空");
        }
        if (dto.getPassword() == null || dto.getPassword().length() < 6
                || !dto.getPassword().matches(".*[A-Za-z].*") || !dto.getPassword().matches(".*\\d.*")) {
            throw new BizException("密码最少6位且须包含字母和数字");
        }
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new BizException("两次输入的密码不一致");
        }
        if (!dto.getPhone().matches("^1\\d{10}$")) {
            throw new BizException("手机号格式不正确");
        }
        if (dto.getIdCard() == null || !dto.getIdCard().matches("^\\d{17}[0-9Xx]$")) {
            throw new BizException("身份证号格式不正确");
        }
    }

    /** 组装登录返回的用户信息，附带角色对应的业务id */
    public UserVO buildUserVO(User user) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setRole(user.getRole());
        vo.setStatus(user.getStatus());
        vo.setPhone(user.getPhone());
        if (Constants.ROLE_PATIENT.equals(user.getRole())) {
            Patient p = patientMapper.selectByUserId(user.getId());
            if (p != null) {
                vo.setPatientId(p.getId());
            }
        } else if (Constants.ROLE_DOCTOR.equals(user.getRole())) {
            Doctor d = doctorMapper.selectByUserId(user.getId());
            if (d != null) {
                vo.setDoctorId(d.getId());
                vo.setDeptId(d.getDeptId());
            }
        }
        return vo;
    }

    // ================= 管理员：用户账号管理 =================

    public List<User> listPending() {
        return userMapper.selectByStatus(Constants.USER_PENDING);
    }

    /** 查询用户列表，可按角色过滤；不包含"待审核"用户(待审核仅在待审核列表中处理，防止绕过审核) */
    public List<User> listUsers(String role) {
        if (role != null && !role.isBlank()) {
            return userMapper.selectByRoleExcludingStatus(role.trim(), Constants.USER_PENDING);
        }
        return userMapper.selectAllExcludingStatus(Constants.USER_PENDING);
    }

    /** 审核：通过 → 正常；不通过 → 删除该注册申请(含病人档案) */
    @Transactional
    public void audit(Long userId, boolean pass) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException("目标用户不存在");
        }
        if (!Constants.USER_PENDING.equals(user.getStatus())) {
            throw new BizException("该用户不在待审核状态");
        }
        if (pass) {
            userMapper.updateStatus(userId, Constants.USER_NORMAL);
        } else {
            Patient p = patientMapper.selectByUserId(userId);
            if (p != null) {
                patientMapper.delete(p.getId());
            }
            userMapper.deleteById(userId);
        }
    }

    /**
     * 冻结/解冻。
     * 待审核用户不可被冻结/解冻——否则"冻结→解冻"会直接把待审核账户变为"正常"，绕过审核。
     */
    public void freeze(Long userId, boolean frozen) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException("目标用户不存在");
        }
        if (Constants.USER_PENDING.equals(user.getStatus())) {
            throw new BizException("该用户尚未审核，请先在待审核列表中处理");
        }
        userMapper.updateStatus(userId, frozen ? Constants.USER_FROZEN : Constants.USER_NORMAL);
    }

    public void resetPassword(Long userId, String newPassword) {
        if (newPassword == null || newPassword.length() < 6
                || !newPassword.matches(".*[A-Za-z].*") || !newPassword.matches(".*\\d.*")) {
            throw new BizException("新密码最少6位且须包含字母和数字");
        }
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException("目标用户不存在");
        }
        userMapper.updatePassword(userId, PasswordUtil.hash(newPassword));
    }
}
