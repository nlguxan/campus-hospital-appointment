package com.campus.dto;

import lombok.Data;

import java.util.List;

/**
 * 医生开具处方请求参数。
 */
@Data
public class CreatePrescriptionDTO {

    /** 就诊记录id */
    private Long visitId;

    /** 处方明细 */
    private List<Item> items;

    @Data
    public static class Item {

        private Long medicineId;

        private Integer quantity;

        /** 用法用量 */
        private String usage;
    }
}
