package com.campus.mapper;

import com.campus.entity.Patient;
import org.apache.ibatis.annotations.*;

@Mapper
public interface PatientMapper {

    @Insert("INSERT INTO t_patient(user_id, id_card, gender, age, allergy) " +
            "VALUES (#{userId}, #{idCard}, #{gender}, #{age}, #{allergy})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Patient patient);

    @Select("SELECT * FROM t_patient WHERE id = #{id}")
    Patient selectById(Long id);

    @Select("SELECT * FROM t_patient WHERE user_id = #{userId}")
    Patient selectByUserId(Long userId);

    @Update("UPDATE t_patient SET id_card = #{idCard}, gender = #{gender}, age = #{age}, " +
            "allergy = #{allergy} WHERE id = #{id}")
    int update(Patient patient);

    /** 删除病人档案(审核不通过时随注册申请一并删除) */
    @Delete("DELETE FROM t_patient WHERE id = #{id}")
    int delete(Long id);
}
