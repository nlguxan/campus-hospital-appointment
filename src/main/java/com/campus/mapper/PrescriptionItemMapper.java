package com.campus.mapper;

import com.campus.entity.PrescriptionItem;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface PrescriptionItemMapper {

    @Insert("INSERT INTO t_prescription_item(prescription_id, medicine_id, quantity, `usage`, price, amount) " +
            "VALUES (#{prescriptionId}, #{medicineId}, #{quantity}, #{usage}, #{price}, #{amount})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(PrescriptionItem item);

    @Select("SELECT pi.id, pi.prescription_id, pi.medicine_id, pi.quantity, pi.`usage`, pi.price, pi.amount, " +
            "m.name AS medicine_name " +
            "FROM t_prescription_item pi LEFT JOIN t_medicine m ON pi.medicine_id = m.id " +
            "WHERE pi.prescription_id = #{prescriptionId}")
    List<PrescriptionItem> selectByPrescription(Long prescriptionId);
}
