package com.campus.controller;

import com.campus.common.AuthUtil;
import com.campus.common.Result;
import com.campus.dto.LoginDTO;
import com.campus.dto.RegisterDTO;
import com.campus.dto.UserVO;
import com.campus.entity.User;
import com.campus.service.AccountService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 账户管理控制器：病人注册/登录/注销；管理员用户审核与账户管理。
 */
@RestController
@RequestMapping("/api")
public class AccountController {

    @Autowired
    private AccountService accountService;

    // ---------- 病人端：注册 / 登录 / 注销 ----------

    @PostMapping("/auth/register")
    public Result<Void> register(@RequestBody RegisterDTO dto) {
        accountService.register(dto);
        return Result.okMsg("注册成功，请等待管理员审核");
    }

    @PostMapping("/auth/login")
    public Result<UserVO> login(@RequestBody LoginDTO dto, HttpSession session) {
        UserVO vo = accountService.login(dto);
        AuthUtil.login(session, vo);
        return Result.ok(vo);
    }

    @PostMapping("/auth/logout")
    public Result<Void> logout(HttpSession session) {
        AuthUtil.logout(session);
        return Result.ok();
    }

    @GetMapping("/auth/me")
    public Result<UserVO> me(HttpSession session) {
        return Result.ok(AuthUtil.current(session));
    }

    // ---------- 管理员：用户账号管理 ----------

    @GetMapping("/admin/users/pending")
    public Result<List<User>> pending(HttpSession session) {
        AuthUtil.requireAdmin(session);
        return Result.ok(accountService.listPending());
    }

    @GetMapping("/admin/users")
    public Result<List<User>> users(@RequestParam(required = false) String role, HttpSession session) {
        AuthUtil.requireAdmin(session);
        return Result.ok(accountService.listUsers(role));
    }

    @PostMapping("/admin/users/{id}/audit")
    public Result<Void> audit(@PathVariable Long id, @RequestParam boolean pass, HttpSession session) {
        AuthUtil.requireAdmin(session);
        accountService.audit(id, pass);
        return Result.ok();
    }

    @PostMapping("/admin/users/{id}/freeze")
    public Result<Void> freeze(@PathVariable Long id, @RequestParam boolean frozen, HttpSession session) {
        AuthUtil.requireAdmin(session);
        accountService.freeze(id, frozen);
        return Result.ok();
    }

    @PostMapping("/admin/users/{id}/resetpwd")
    public Result<Void> resetPassword(@PathVariable Long id, @RequestBody Map<String, String> body, HttpSession session) {
        AuthUtil.requireAdmin(session);
        accountService.resetPassword(id, body.get("password"));
        return Result.ok();
    }
}
