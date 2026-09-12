package com.campus.mapper;

import com.campus.entity.Doctor;
import org.apache.ibatis.annotations.*;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface DoctorMapper {

    String BASE_SELECT =
            "SELECT d.id, d.user_id, d.dept_id, d.title, d.specialty, d.intro, d.reg_fee, d.daily_quota, " +
            "dep.name AS dept_name, u.real_name AS real_name, u.status AS user_status " +
            "FROM t_doctor d " +
            "LEFT JOIN t_department dep ON d.dept_id = dep.id " +
            "LEFT JOIN t_user u ON d.user_id = u.id ";

    @Insert("INSERT INTO t_doctor(user_id, dept_id, title, specialty, intro, reg_fee, daily_quota) " +
            "VALUES (#{userId}, #{deptId}, #{title}, #{specialty}, #{intro}, #{regFee}, #{dailyQuota})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Doctor doctor);

    @Select(BASE_SELECT + "WHERE d.id = #{id}")
    Doctor selectById(Long id);

    @Select("SELECT * FROM t_doctor WHERE user_id = #{userId}")
    Doctor selectByUserId(Long userId);

    /** 病人端：仅返回账户状态为"正常"的医生(冻结医生不参与接诊) */
    @Select(BASE_SELECT + "WHERE d.dept_id = #{deptId} AND u.status = '正常' ORDER BY d.id")
    List<Doctor> selectByDept(Long deptId);

    @Select(BASE_SELECT + "ORDER BY d.id")
    List<Doctor> selectAll();

    /** 某科室下的医生数量(用于科室删除前校验) */
    @Select("SELECT COUNT(*) FROM t_doctor WHERE dept_id = #{deptId}")
    int countByDept(Long deptId);

    @Update("UPDATE t_doctor SET dept_id = #{deptId}, title = #{title}, specialty = #{specialty}, " +
            "intro = #{intro}, reg_fee = #{regFee}, daily_quota = #{dailyQuota} WHERE id = #{id}")
    int update(Doctor doctor);

    @Delete("DELETE FROM t_doctor WHERE id = #{id}")
    int delete(Long id);
}
