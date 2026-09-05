-- =============================================================
-- 校医院预约管理系统  数据库物理结构设计（MySQL）
-- 14 张数据表，按 DROP + CREATE 顺序排列，每次启动重建便于开发演示
-- 表间关系以逻辑外键（= 被引用表主键的索引）实现，不建物理外键约束
-- =============================================================

DROP TABLE IF EXISTS t_payment_item;
DROP TABLE IF EXISTS t_payment;
DROP TABLE IF EXISTS t_material;
DROP TABLE IF EXISTS t_medicine;
DROP TABLE IF EXISTS t_prescription_item;
DROP TABLE IF EXISTS t_prescription;
DROP TABLE IF EXISTS t_check_report;
DROP TABLE IF EXISTS t_medical_record;
DROP TABLE IF EXISTS t_visit;
DROP TABLE IF EXISTS t_appointment;
DROP TABLE IF EXISTS t_doctor;
DROP TABLE IF EXISTS t_department;
DROP TABLE IF EXISTS t_patient;
DROP TABLE IF EXISTS t_user;

-- ---------- 1. t_user 用户表 ----------
CREATE TABLE t_user (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    username    VARCHAR(50)  NOT NULL COMMENT '用户名(唯一)',
    password    VARCHAR(100) NOT NULL COMMENT '密码(加密)',
    role        VARCHAR(20)  NOT NULL DEFAULT 'patient' COMMENT '角色 patient/doctor/admin',
    status      VARCHAR(10)  NOT NULL DEFAULT '待审核' COMMENT '状态 待审核/正常/冻结',
    real_name   VARCHAR(50)  NOT NULL COMMENT '真实姓名',
    phone       VARCHAR(11)  NOT NULL COMMENT '手机号',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    last_login  DATETIME     NULL COMMENT '最后登录时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户表';

-- ---------- 2. t_patient 病人信息表 ----------
CREATE TABLE t_patient (
    id      BIGINT       NOT NULL AUTO_INCREMENT COMMENT '病人ID',
    user_id BIGINT       NOT NULL COMMENT '关联用户id',
    id_card VARCHAR(18)  NOT NULL COMMENT '身份证号',
    gender  VARCHAR(4)   NOT NULL COMMENT '性别',
    age     INT          NOT NULL COMMENT '年龄',
    address VARCHAR(100) NULL COMMENT '住址',
    allergy VARCHAR(200) NULL COMMENT '过敏史',
    PRIMARY KEY (id),
    KEY idx_user_id (user_id),
    UNIQUE KEY uk_id_card (id_card)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '病人信息表';

-- ---------- 3. t_doctor 医生信息表 ----------
CREATE TABLE t_doctor (
    id          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '医生ID',
    user_id     BIGINT        NOT NULL COMMENT '关联用户id',
    dept_id     BIGINT        NOT NULL COMMENT '所属科室id',
    title       VARCHAR(20)   NOT NULL COMMENT '职称',
    specialty   VARCHAR(100)  NULL COMMENT '擅长',
    intro       VARCHAR(500)  NULL COMMENT '简介',
    reg_fee     DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '挂号费',
    daily_quota INT           NOT NULL DEFAULT 30 COMMENT '每日可约号源上限',
    PRIMARY KEY (id),
    KEY idx_user_id (user_id),
    KEY idx_dept_id (dept_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '医生信息表';

-- ---------- 4. t_department 科室表 ----------
CREATE TABLE t_department (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '科室ID',
    name        VARCHAR(50)  NOT NULL COMMENT '科室名称(唯一)',
    location    VARCHAR(50)  NULL COMMENT '位置',
    description VARCHAR(200) NULL COMMENT '简介',
    PRIMARY KEY (id),
    UNIQUE KEY uk_name (name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '科室表';

-- ---------- 5. t_appointment 预约单表 ----------
CREATE TABLE t_appointment (
    id           BIGINT        NOT NULL AUTO_INCREMENT COMMENT '预约单ID',
    patient_id   BIGINT        NOT NULL COMMENT '病人id',
    doctor_id    BIGINT        NOT NULL COMMENT '医生id',
    dept_id      BIGINT        NOT NULL COMMENT '科室id',
    appoint_date DATE          NOT NULL COMMENT '就诊日期',
    time_slot    VARCHAR(20)   NOT NULL COMMENT '就诊时段',
    queue_no     INT           NOT NULL COMMENT '就诊序号',
    reg_fee      DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '挂号费',
    status       VARCHAR(20)   NOT NULL DEFAULT '已预约' COMMENT '已预约/就诊中/已取消/已完成',
    create_time  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '预约时间',
    cancel_time  DATETIME      NULL COMMENT '取消时间',
    PRIMARY KEY (id),
    KEY idx_patient_id (patient_id),
    KEY idx_doctor_date (doctor_id, appoint_date, status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '预约单表';

-- ---------- 6. t_visit 就诊记录表 ----------
CREATE TABLE t_visit (
    id             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '就诊记录ID',
    appointment_id BIGINT       NOT NULL COMMENT '预约单id',
    patient_id     BIGINT       NOT NULL COMMENT '病人id',
    doctor_id      BIGINT       NOT NULL COMMENT '医生id',
    visit_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '就诊时间',
    status         VARCHAR(20)  NOT NULL DEFAULT '就诊中' COMMENT '状态 就诊中/已完成',
    complaints     VARCHAR(500) NULL COMMENT '症状',
    diagnosis      VARCHAR(500) NULL COMMENT '诊断',
    PRIMARY KEY (id),
    KEY idx_appointment_id (appointment_id),
    KEY idx_patient_id (patient_id),
    KEY idx_doctor_id (doctor_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '就诊记录表';

-- ---------- 7. t_medical_record 电子病历表 ----------
CREATE TABLE t_medical_record (
    id              BIGINT      NOT NULL AUTO_INCREMENT COMMENT '病历ID',
    visit_id        BIGINT      NOT NULL COMMENT '就诊记录id',
    medical_history VARCHAR(500) NULL COMMENT '现病史',
    check_advice    VARCHAR(500) NULL COMMENT '检查建议',
    treatment       VARCHAR(500) NULL COMMENT '医嘱',
    content         TEXT        NULL COMMENT '病历内容',
    create_time     DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_visit_id (visit_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '电子病历表';

-- ---------- 8. t_check_report 检查报告表 ----------
CREATE TABLE t_check_report (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '报告ID',
    visit_id    BIGINT       NOT NULL COMMENT '就诊记录id',
    patient_id  BIGINT       NOT NULL COMMENT '病人id',
    doctor_id   BIGINT       NOT NULL COMMENT '开具医生id',
    item_name   VARCHAR(100) NOT NULL COMMENT '检查项目',
    result      TEXT         NULL COMMENT '检查结果',
    status      VARCHAR(10)  NOT NULL DEFAULT '待出' COMMENT '状态 待出/已出',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '报告生成时间',
    PRIMARY KEY (id),
    KEY idx_visit_id (visit_id),
    KEY idx_patient_id (patient_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '检查报告表';

-- ---------- 9. t_prescription 处方表 ----------
CREATE TABLE t_prescription (
    id           BIGINT        NOT NULL AUTO_INCREMENT COMMENT '处方ID',
    visit_id     BIGINT        NOT NULL COMMENT '就诊记录id',
    doctor_id    BIGINT        NOT NULL COMMENT '医生id',
    patient_id   BIGINT        NOT NULL COMMENT '病人id',
    total_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '总金额',
    status       VARCHAR(10)   NOT NULL DEFAULT '待缴费' COMMENT '待缴费/已缴费/已取消',
    create_time  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '开方时间',
    PRIMARY KEY (id),
    KEY idx_visit_id (visit_id),
    KEY idx_patient_id (patient_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '处方表';

-- ---------- 10. t_prescription_item 处方明细表 ----------
CREATE TABLE t_prescription_item (
    id              BIGINT        NOT NULL AUTO_INCREMENT COMMENT '明细ID',
    prescription_id BIGINT        NOT NULL COMMENT '处方id',
    medicine_id     BIGINT        NOT NULL COMMENT '药品id',
    quantity        INT           NOT NULL DEFAULT 1 COMMENT '数量',
    `usage`         VARCHAR(100)  NOT NULL COMMENT '用法用量',
    price           DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '单价',
    amount          DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '金额',
    PRIMARY KEY (id),
    KEY idx_prescription_id (prescription_id),
    KEY idx_medicine_id (medicine_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '处方明细表';

-- ---------- 11. t_medicine 药品表 ----------
CREATE TABLE t_medicine (
    id     BIGINT        NOT NULL AUTO_INCREMENT COMMENT '药品ID',
    name   VARCHAR(50)   NOT NULL COMMENT '药品名称(唯一)',
    spec   VARCHAR(50)   NOT NULL COMMENT '规格',
    unit   VARCHAR(10)   NOT NULL COMMENT '单位',
    price  DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '单价',
    stock  INT           NOT NULL DEFAULT 0 COMMENT '库存',
    status VARCHAR(10)   NOT NULL DEFAULT '在用' COMMENT '在用/停用',
    PRIMARY KEY (id),
    UNIQUE KEY uk_name (name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '药品表';

-- ---------- 12. t_material 物资表 ----------
CREATE TABLE t_material (
    id       BIGINT        NOT NULL AUTO_INCREMENT COMMENT '物资ID',
    name     VARCHAR(50)   NOT NULL COMMENT '物资名称(唯一)',
    category VARCHAR(20)   NOT NULL COMMENT '类别 耗材/设备',
    spec     VARCHAR(50)   NULL COMMENT '规格',
    unit     VARCHAR(10)   NOT NULL COMMENT '单位',
    quantity INT           NOT NULL DEFAULT 0 COMMENT '数量',
    price    DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '单价',
    PRIMARY KEY (id),
    UNIQUE KEY uk_name (name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '物资表';

-- ---------- 13. t_payment 缴费单表 ----------
CREATE TABLE t_payment (
    id           BIGINT        NOT NULL AUTO_INCREMENT COMMENT '缴费单ID',
    patient_id   BIGINT        NOT NULL COMMENT '病人id',
    pay_type     VARCHAR(20)   NOT NULL COMMENT '类型 挂号/药品/检查',
    order_id     BIGINT        NOT NULL COMMENT '关联单据id(预约/处方/检查)',
    total_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '总金额',
    status       VARCHAR(10)   NOT NULL DEFAULT '待缴费' COMMENT '待缴费/已缴费/已退款',
    create_time  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    pay_time     DATETIME      NULL COMMENT '支付时间',
    PRIMARY KEY (id),
    KEY idx_patient_id (patient_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '缴费单表';

-- ---------- 14. t_payment_item 缴费明细表 ----------
CREATE TABLE t_payment_item (
    id         BIGINT        NOT NULL AUTO_INCREMENT COMMENT '明细ID',
    payment_id BIGINT        NOT NULL COMMENT '缴费单id',
    item_name  VARCHAR(100)  NOT NULL COMMENT '收费项',
    amount     DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '金额',
    PRIMARY KEY (id),
    KEY idx_payment_id (payment_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '缴费明细表';
