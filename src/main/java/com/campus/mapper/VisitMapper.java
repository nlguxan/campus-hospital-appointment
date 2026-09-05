package com.campus.mapper;

import com.campus.entity.Visit;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface VisitMapper {

    String JOIN_SELECT =
            "SELECT v.id, v.appointment_id, v.patient_id, v.doctor_id, v.visit_time, v.status, " +
            "v.complaints, v.diagnosis, " +
            "u.real_name AS patient_name, ud.real_name AS doctor_name " +
            "FROM t_visit v " +
            "LEFT JOIN t_patient p ON v.patient_id = p.id " +
            "LEFT JOIN t_user u ON p.user_id = u.id " +
            "LEFT JOIN t_doctor doc ON v.doctor_id = doc.id " +
            "LEFT JOIN t_user ud ON doc.user_id = ud.id ";

    @Insert("INSERT INTO t_visit(appointment_id, patient_id, doctor_id, status) " +
            "VALUES (#{appointmentId}, #{patientId}, #{doctorId}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Visit visit);

    @Select(JOIN_SELECT + "WHERE v.id = #{id}")
    Visit selectById(Long id);

    @Select("SELECT * FROM t_visit WHERE appointment_id = #{appointmentId} ORDER BY id DESC LIMIT 1")
    Visit selectByAppointment(Long appointmentId);

    @Select(JOIN_SELECT + "WHERE v.patient_id = #{patientId} ORDER BY v.visit_time DESC")
    List<Visit> selectByPatient(Long patientId);

    @Update("UPDATE t_visit SET complaints = #{complaints}, diagnosis = #{diagnosis} WHERE id = #{id}")
    int updateDiagnosis(@Param("id") Long id, @Param("complaints") String complaints,
                        @Param("diagnosis") String diagnosis);

    @Update("UPDATE t_visit SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") String status);
}
