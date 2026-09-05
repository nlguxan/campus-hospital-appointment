package com.campus.mapper;

import com.campus.entity.Material;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface MaterialMapper {

    @Insert("INSERT INTO t_material(name, category, spec, unit, quantity, price) " +
            "VALUES (#{name}, #{category}, #{spec}, #{unit}, #{quantity}, #{price})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Material material);

    @Select("SELECT * FROM t_material WHERE id = #{id}")
    Material selectById(Long id);

    @Select("SELECT * FROM t_material WHERE name = #{name}")
    Material selectByName(String name);

    @Select("SELECT * FROM t_material ORDER BY id")
    List<Material> selectAll();

    @Update("UPDATE t_material SET name = #{name}, category = #{category}, spec = #{spec}, " +
            "unit = #{unit}, quantity = #{quantity}, price = #{price} WHERE id = #{id}")
    int update(Material material);

    @Delete("DELETE FROM t_material WHERE id = #{id}")
    int delete(Long id);
}
