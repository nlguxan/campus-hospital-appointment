package com.campus.common;

/**
 * 系统业务常量：角色、状态、缴费类型等。
 */
public final class Constants {

    private Constants() {
    }

    // ---------- 角色 ----------
    public static final String ROLE_PATIENT = "patient";
    public static final String ROLE_DOCTOR = "doctor";
    public static final String ROLE_ADMIN = "admin";

    // ---------- 用户状态 ----------
    public static final String USER_PENDING = "待审核";
    public static final String USER_NORMAL = "正常";
    public static final String USER_FROZEN = "冻结";

    // ---------- 预约单状态 ----------
    public static final String APPT_BOOKED = "已预约";
    public static final String APPT_VISITING = "就诊中";
    public static final String APPT_CANCELED = "已取消";
    public static final String APPT_FINISHED = "已完成";

    // ---------- 就诊记录状态 ----------
    public static final String VISIT_VISITING = "就诊中";
    public static final String VISIT_FINISHED = "已完成";

    // ---------- 处方状态 ----------
    public static final String PRES_PENDING = "待缴费";
    public static final String PRES_PAID = "已缴费";
    public static final String PRES_CANCELED = "已取消";

    // ---------- 检查报告状态 ----------
    public static final String REPORT_PENDING = "待出";
    public static final String REPORT_DONE = "已出";

    // ---------- 药品状态 ----------
    public static final String MEDICINE_ON = "在用";
    public static final String MEDICINE_OFF = "停用";

    // ---------- 缴费单状态 ----------
    public static final String PAY_PENDING = "待缴费";
    public static final String PAY_PAID = "已缴费";
    public static final String PAY_CANCELED = "已取消";

    // ---------- 缴费类型 ----------
    public static final String PAY_TYPE_REG = "挂号";
    public static final String PAY_TYPE_MED = "药品";
    public static final String PAY_TYPE_CHECK = "检查";
}
