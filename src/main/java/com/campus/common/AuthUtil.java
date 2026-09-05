package com.campus.common;

import com.campus.dto.UserVO;
import jakarta.servlet.http.HttpSession;

/**
 * 会话与权限工具：基于 HttpSession 保存登录用户，并提供角色校验。
 */
public final class AuthUtil {

    public static final String LOGIN_USER = "loginUser";

    private AuthUtil() {
    }

    public static void login(HttpSession session, UserVO vo) {
        session.setAttribute(LOGIN_USER, vo);
    }

    public static void logout(HttpSession session) {
        session.invalidate();
    }

    public static UserVO current(HttpSession session) {
        Object o = session == null ? null : session.getAttribute(LOGIN_USER);
        if (o == null) {
            throw new BizException("请登录后再操作");
        }
        return (UserVO) o;
    }

    public static UserVO requireAdmin(HttpSession session) {
        UserVO u = current(session);
        if (!Constants.ROLE_ADMIN.equals(u.getRole())) {
            throw new BizException("无管理员权限");
        }
        return u;
    }

    public static UserVO requireDoctor(HttpSession session) {
        UserVO u = current(session);
        if (!Constants.ROLE_DOCTOR.equals(u.getRole())) {
            throw new BizException("无医生权限");
        }
        return u;
    }

    public static UserVO requirePatient(HttpSession session) {
        UserVO u = current(session);
        if (!Constants.ROLE_PATIENT.equals(u.getRole())) {
            throw new BizException("无病人权限");
        }
        return u;
    }
}
