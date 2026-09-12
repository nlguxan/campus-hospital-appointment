package com.campus.mapper;

import com.campus.entity.MedicalRecord;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface MedicalRecordMapper {

    @Insert("INSERT INTO t_medical_record(visit_id, medical_history, check_advice, treatment, content) " +
            "VALUES (#{visitId}, #{medicalHistory}, #{checkAdvice}, #{treatment}, #{content})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(MedicalRecord record);

    @Select("SELECT * FROM t_medical_record WHERE visit_id = #{visitId}")
    MedicalRecord selectByVisit(Long visitId);

    /** 更新已有病历(保证"一份就诊记录对应一份病历") */
    @Update("UPDATE t_medical_record SET medical_history = #{medicalHistory}, check_advice = #{checkAdvice}, " +
            "treatment = #{treatment}, content = #{content} WHERE id = #{id}")
    int update(MedicalRecord record);

    /** 查询某病人的所有病历：病历关联就诊记录，就诊记录关联病人 */
    @Select("SELECT mr.* FROM t_medical_record mr " +
            "JOIN t_visit v ON mr.visit_id = v.id " +
            "WHERE v.patient_id = #{patientId} ORDER BY mr.create_time DESC")
    List<MedicalRecord> selectByPatient(Long patientId);
}
