package com.campus.mapper;

import com.campus.entity.Appointment;
import org.apache.ibatis.annotations.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface AppointmentMapper {

    String JOIN_SELECT =
            "SELECT a.id, a.patient_id, a.doctor_id, a.dept_id, a.appoint_date, a.time_slot, a.queue_no, " +
            "a.reg_fee, a.status, a.create_time, a.cancel_time, " +
            "u.real_name AS patient_name, ud.real_name AS doctor_name, dep.name AS dept_name, " +
            "(SELECT p.status FROM t_payment p WHERE p.order_id = a.id AND p.pay_type = '挂号' " +
            " ORDER BY p.id DESC LIMIT 1) AS pay_status " +
            "FROM t_appointment a " +
            "LEFT JOIN t_patient p ON a.patient_id = p.id " +
            "LEFT JOIN t_user u ON p.user_id = u.id " +
            "LEFT JOIN t_doctor doc ON a.doctor_id = doc.id " +
            "LEFT JOIN t_user ud ON doc.user_id = ud.id " +
            "LEFT JOIN t_department dep ON a.dept_id = dep.id ";

    @Insert("INSERT INTO t_appointment(patient_id, doctor_id, dept_id, appoint_date, time_slot, queue_no, reg_fee, status) " +
            "VALUES (#{patientId}, #{doctorId}, #{deptId}, #{appointDate}, #{timeSlot}, #{queueNo}, #{regFee}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Appointment appointment);

    @Select("SELECT * FROM t_appointment WHERE id = #{id}")
    Appointment selectById(Long id);

    @Select(JOIN_SELECT + "WHERE a.patient_id = #{patientId} ORDER BY a.create_time DESC")
    List<Appointment> selectByPatient(Long patientId);

    /** 医生当日候诊队列：当日该医生“已预约”的号，先按时段升序、同时段再按就诊序号升序 */
    @Select(JOIN_SELECT + "WHERE a.doctor_id = #{doctorId} AND a.appoint_date = #{date} AND a.status = '已预约' " +
            "ORDER BY a.time_slot ASC, a.queue_no ASC")
    List<Appointment> selectQueue(@Param("doctorId") Long doctorId, @Param("date") LocalDate date);

    /** 某医生某日期“占号”数量(已预约/就诊中)，用于校验每日可约上线 */
    @Select("SELECT COUNT(*) FROM t_appointment WHERE doctor_id = #{doctorId} AND appoint_date = #{date} " +
            "AND status IN ('已预约', '就诊中')")
    int countBookedByDoctorAndDate(@Param("doctorId") Long doctorId, @Param("date") LocalDate date);

    /** 同一病人同一医生同一时段是否已预约(防重复) */
    @Select("SELECT COUNT(*) FROM t_appointment WHERE patient_id = #{patientId} AND doctor_id = #{doctorId} " +
            "AND appoint_date = #{date} AND time_slot = #{timeSlot} AND status IN ('已预约', '就诊中')")
    int countRepeat(@Param("patientId") Long patientId, @Param("doctorId") Long doctorId,
                    @Param("date") LocalDate date, @Param("timeSlot") String timeSlot);

    /** 当日该医生当前最大就诊序号，用于生成下一号 */
    @Select("SELECT COALESCE(MAX(queue_no), 0) FROM t_appointment " +
            "WHERE doctor_id = #{doctorId} AND appoint_date = #{date}")
    int maxQueueNo(@Param("doctorId") Long doctorId, @Param("date") LocalDate date);

    @Update("UPDATE t_appointment SET status = #{status}, cancel_time = #{cancelTime} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") String status,
                     @Param("cancelTime") LocalDateTime cancelTime);

    /** 管理员按多条件组合查询预约单 */
    @Select("<script>" + JOIN_SELECT +
            "WHERE 1=1 " +
            "<if test='date != null'> AND a.appoint_date = #{date} </if>" +
            "<if test='deptId != null'> AND a.dept_id = #{deptId} </if>" +
            "<if test='doctorId != null'> AND a.doctor_id = #{doctorId} </if>" +
            "<if test='patientId != null'> AND a.patient_id = #{patientId} </if>" +
            "<if test='status != null and status != \"\"'> AND a.status = #{status} </if>" +
            "ORDER BY a.create_time DESC" +
            "</script>")
    List<Appointment> selectByCondition(@Param("date") LocalDate date, @Param("deptId") Long deptId,
                                        @Param("doctorId") Long doctorId, @Param("patientId") Long patientId,
                                        @Param("status") String status);
}
