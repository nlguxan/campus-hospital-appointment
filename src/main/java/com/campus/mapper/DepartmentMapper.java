package com.campus.mapper;

import com.campus.entity.Department;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface DepartmentMapper {

    @Insert("INSERT INTO t_department(name, location, description) VALUES (#{name}, #{location}, #{description})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Department department);

    @Select("SELECT * FROM t_department WHERE id = #{id}")
    Department selectById(Long id);

    @Select("SELECT * FROM t_department WHERE name = #{name}")
    Department selectByName(String name);

    @Select("SELECT * FROM t_department ORDER BY id")
    List<Department> selectAll();

    @Update("UPDATE t_department SET name = #{name}, location = #{location}, description = #{description} WHERE id = #{id}")
    int update(Department department);

    @Delete("DELETE FROM t_department WHERE id = #{id}")
    int delete(Long id);
}
