package com.campus.mapper;

import com.campus.entity.Medicine;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface MedicineMapper {

    @Insert("INSERT INTO t_medicine(name, spec, unit, price, stock, status) " +
            "VALUES (#{name}, #{spec}, #{unit}, #{price}, #{stock}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Medicine medicine);

    @Select("SELECT * FROM t_medicine WHERE id = #{id}")
    Medicine selectById(Long id);

    @Select("SELECT * FROM t_medicine WHERE name = #{name}")
    Medicine selectByName(String name);

    @Select("SELECT * FROM t_medicine ORDER BY id")
    List<Medicine> selectAll();

    /** 医生开方仅显示在用的药品 */
    @Select("SELECT * FROM t_medicine WHERE status = '在用' ORDER BY id")
    List<Medicine> selectInUse();

    @Update("UPDATE t_medicine SET name = #{name}, spec = #{spec}, unit = #{unit}, price = #{price}, " +
            "stock = #{stock}, status = #{status} WHERE id = #{id}")
    int update(Medicine medicine);

    /** 库存增减(提交处方扣减为负数，补货/退还为正数) */
    @Update("UPDATE t_medicine SET stock = stock + #{delta} WHERE id = #{id}")
    int updateStock(@Param("id") Long id, @Param("delta") Integer delta);

    @Delete("DELETE FROM t_medicine WHERE id = #{id}")
    int delete(Long id);
}
