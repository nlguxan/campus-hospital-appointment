package com.campus.mapper;

import com.campus.entity.PaymentItem;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface PaymentItemMapper {

    @Insert("INSERT INTO t_payment_item(payment_id, item_name, amount) " +
            "VALUES (#{paymentId}, #{itemName}, #{amount})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(PaymentItem item);

    @Select("SELECT * FROM t_payment_item WHERE payment_id = #{paymentId} ORDER BY id")
    List<PaymentItem> selectByPayment(Long paymentId);
}
