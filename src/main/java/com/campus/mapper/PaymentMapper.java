package com.campus.mapper;

import com.campus.entity.Payment;
import org.apache.ibatis.annotations.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface PaymentMapper {

    @Insert("INSERT INTO t_payment(patient_id, pay_type, order_id, total_amount, status) " +
            "VALUES (#{patientId}, #{payType}, #{orderId}, #{totalAmount}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Payment payment);

    @Select("SELECT * FROM t_payment WHERE id = #{id}")
    Payment selectById(Long id);

    @Select("SELECT p.*, u.real_name AS patient_name " +
            "FROM t_payment p LEFT JOIN t_patient pat ON p.patient_id = pat.id " +
            "LEFT JOIN t_user u ON pat.user_id = u.id " +
            "WHERE p.patient_id = #{patientId} ORDER BY p.create_time DESC")
    List<Payment> selectByPatient(Long patientId);

    /** 病人待缴费列表 */
    @Select("SELECT p.*, u.real_name AS patient_name " +
            "FROM t_payment p LEFT JOIN t_patient pat ON p.patient_id = pat.id " +
            "LEFT JOIN t_user u ON pat.user_id = u.id " +
            "WHERE p.patient_id = #{patientId} AND p.status = '待缴费' ORDER BY p.create_time DESC")
    List<Payment> selectPendingOfPatient(Long patientId);

    /** 根据关联单据与类型查找缴费单(用于支付成功后联动更新单据状态) */
    @Select("SELECT * FROM t_payment WHERE order_id = #{orderId} AND pay_type = #{payType} " +
            "ORDER BY id DESC LIMIT 1")
    Payment selectByOrderAndType(@Param("orderId") Long orderId, @Param("payType") String payType);

    @Update("UPDATE t_payment SET status = #{status}, pay_time = #{payTime} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") String status,
                     @Param("payTime") LocalDateTime payTime);

    /** 已缴费金额合计(统计报表用) */
    @Select("SELECT COALESCE(SUM(total_amount), 0) FROM t_payment WHERE status = '已缴费'")
    BigDecimal sumPaidAmount();

    /** 各科室预约量统计(统计报表用) */
    @Select("SELECT d.name AS deptName, COUNT(a.id) AS cnt FROM t_department d " +
            "LEFT JOIN t_appointment a ON a.dept_id = d.id " +
            "GROUP BY d.id, d.name ORDER BY d.id")
    List<java.util.Map<String, Object>> countAppointByDept();
}
