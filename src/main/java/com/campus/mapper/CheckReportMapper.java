package com.campus.mapper;

import com.campus.entity.CheckReport;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CheckReportMapper {

    String JOIN_SELECT =
            "SELECT r.id, r.visit_id, r.patient_id, r.doctor_id, r.item_name, r.result, r.status, r.create_time, " +
            "u.real_name AS patient_name, ud.real_name AS doctor_name " +
            "FROM t_check_report r " +
            "LEFT JOIN t_patient p ON r.patient_id = p.id " +
            "LEFT JOIN t_user u ON p.user_id = u.id " +
            "LEFT JOIN t_doctor doc ON r.doctor_id = doc.id " +
            "LEFT JOIN t_user ud ON doc.user_id = ud.id ";

    @Insert("INSERT INTO t_check_report(visit_id, patient_id, doctor_id, item_name, status) " +
            "VALUES (#{visitId}, #{patientId}, #{doctorId}, #{itemName}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(CheckReport report);

    @Select("SELECT * FROM t_check_report WHERE id = #{id}")
    CheckReport selectById(Long id);

    @Select(JOIN_SELECT + "WHERE r.visit_id = #{visitId} ORDER BY r.create_time DESC")
    List<CheckReport> selectByVisit(Long visitId);

    @Select(JOIN_SELECT + "WHERE r.patient_id = #{patientId} ORDER BY r.create_time DESC")
    List<CheckReport> selectByPatient(Long patientId);

    @Update("UPDATE t_check_report SET result = #{result}, status = #{status} WHERE id = #{id}")
    int updateResult(@Param("id") Long id, @Param("result") String result, @Param("status") String status);
}
