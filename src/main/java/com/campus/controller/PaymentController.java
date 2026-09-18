package com.campus.controller;

import com.campus.common.AuthUtil;
import com.campus.common.Result;
import com.campus.dto.UserVO;
import com.campus.entity.Payment;
import com.campus.entity.PaymentItem;
import com.campus.service.PaymentService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 病人在线缴费控制器：待缴费列表、支付、缴费明细、退费。
 */
@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @GetMapping("/pending")
    public Result<List<Payment>> pending(HttpSession session) {
        UserVO user = AuthUtil.requirePatient(session);
        return Result.ok(paymentService.listPending(user.getPatientId()));
    }

    @GetMapping("/my")
    public Result<List<Payment>> myPayments(HttpSession session) {
        UserVO user = AuthUtil.requirePatient(session);
        return Result.ok(paymentService.listPayments(user.getPatientId()));
    }

    @GetMapping("/{id}/items")
    public Result<List<PaymentItem>> items(@PathVariable Long id, HttpSession session) {
        AuthUtil.requirePatient(session);
        return Result.ok(paymentService.listItems(id));
    }

    @PostMapping("/{id}/pay")
    public Result<Void> pay(@PathVariable Long id, HttpSession session) {
        UserVO user = AuthUtil.requirePatient(session);
        paymentService.pay(id, user.getPatientId());
        return Result.ok();
    }

    @PostMapping("/{id}/refund")
    public Result<Void> refund(@PathVariable Long id, HttpSession session) {
        UserVO user = AuthUtil.requirePatient(session);
        paymentService.refund(id, user.getPatientId());
        return Result.ok();
    }
}
