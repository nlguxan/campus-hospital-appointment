package com.campus.mapper;

import com.campus.entity.Prescription;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface PrescriptionMapper {

    String JOIN_SELECT =
            "SELECT pr.id, pr.visit_id, pr.doctor_id, pr.patient_id, pr.total_amount, pr.status, pr.create_time, " +
            "u.real_name AS patient_name, ud.real_name AS doctor_name " +
            "FROM t_prescription pr " +
            "LEFT JOIN t_patient p ON pr.patient_id = p.id " +
            "LEFT JOIN t_user u ON p.user_id = u.id " +
            "LEFT JOIN t_doctor doc ON pr.doctor_id = doc.id " +
            "LEFT JOIN t_user ud ON doc.user_id = ud.id ";

    @Insert("INSERT INTO t_prescription(visit_id, doctor_id, patient_id, total_amount, status) " +
            "VALUES (#{visitId}, #{doctorId}, #{patientId}, #{totalAmount}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Prescription prescription);

    @Select("SELECT * FROM t_prescription WHERE id = #{id}")
    Prescription selectById(Long id);

    @Select(JOIN_SELECT + "WHERE pr.visit_id = #{visitId}")
    List<Prescription> selectByVisit(Long visitId);

    @Select(JOIN_SELECT + "WHERE pr.patient_id = #{patientId} ORDER BY pr.create_time DESC")
    List<Prescription> selectByPatient(Long patientId);

    @Update("UPDATE t_prescription SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") String status);
}
