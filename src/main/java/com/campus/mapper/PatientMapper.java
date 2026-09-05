package com.campus.mapper;

import com.campus.entity.Patient;
import org.apache.ibatis.annotations.*;

@Mapper
public interface PatientMapper {

    @Insert("INSERT INTO t_patient(user_id, id_card, gender, age, address, allergy) " +
            "VALUES (#{userId}, #{idCard}, #{gender}, #{age}, #{address}, #{allergy})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Patient patient);

    @Select("SELECT * FROM t_patient WHERE id = #{id}")
    Patient selectById(Long id);

    @Select("SELECT * FROM t_patient WHERE user_id = #{userId}")
    Patient selectByUserId(Long userId);

    @Update("UPDATE t_patient SET id_card = #{idCard}, gender = #{gender}, age = #{age}, " +
            "address = #{address}, allergy = #{allergy} WHERE id = #{id}")
    int update(Patient patient);
}
