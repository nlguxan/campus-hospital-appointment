package com.campus.dto;

import lombok.Data;

import java.util.List;

/**
 * 医生开具处方请求参数。
 */
@Data
public class CreatePrescriptionDTO {

    private Long visitId;

    private List<Item> items;

    @Data
    public static class Item {

        private Long medicineId;

        private Integer quantity;

        private String usage;
    }
}
