package com.campus.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 统计报表数据(功能点 3-3)：预约/就诊计数与收费汇总。
 * 初始版本只做计数汇总，不做图表。
 */
@Data
public class StatisticsVO {

    /** 预约单总数 */
    private int appointTotal;

    /** 已预约数 */
    private int appointBooked;

    /** 就诊中数 */
    private int appointVisiting;

    /** 已完成数 */
    private int appointFinished;

    /** 已取消数 */
    private int appointCanceled;

    /** 就诊记录总数 */
    private int visitTotal;

    /** 就诊已完成数 */
    private int visitFinished;

    /** 已缴费金额合计 */
    private BigDecimal paidAmount;

    /** 各科室预约量：[{deptName, cnt}] */
    private List<Map<String, Object>> deptAppointStats;
}
