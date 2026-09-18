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

    private int appointTotal;

    private int appointBooked;

    private int appointVisiting;

    private int appointFinished;

    private int appointCanceled;

    private int visitTotal;

    private int visitFinished;

    private BigDecimal paidAmount;

    /** 各科室预约量：[{deptName, cnt}] */
    private List<Map<String, Object>> deptAppointStats;
}
