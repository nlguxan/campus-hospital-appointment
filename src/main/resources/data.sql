-- =============================================================
-- 校医院预约管理系统  初始数据
-- 密码统一使用 SHA2(str, 256) 存储（与服务端 SHA-256 加密一致）
-- 演示账号：
--   管理员：admin  / admin123
--   医生：  doctor1 / doctor123     doctor2 / doctor123
--   病人：  zhangsan / patient123 (待审核), lisi / patient123 (正常)
-- =============================================================

-- ---------- 科室 ----------
INSERT INTO t_department (id, name, location, description) VALUES
    (1, '内科',   '门诊楼1层', '呼吸、消化、心血管等内科疾病诊治'),
    (2, '外科',   '门诊楼2层', '普外科、创伤等外科疾病诊治'),
    (3, '儿科',   '门诊楼1层', '儿童常见病与多发病诊治'),
    (4, '口腔科', '门诊楼3层', '口腔疾病诊断与治疗');

-- ---------- 用户(管理员) ----------
INSERT INTO t_user (id, username, password, role, status, real_name, phone) VALUES
    (1, 'admin', SHA2('admin123', 256), 'admin', '正常', '系统管理员', '13900000000');

-- ---------- 用户 + 医生档案 ----------
INSERT INTO t_user (id, username, password, role, status, real_name, phone) VALUES
    (2, 'doctor1', SHA2('doctor123', 256), 'doctor', '正常', '王伟', '13700000001'),
    (3, 'doctor2', SHA2('doctor123', 256), 'doctor', '正常', '李娜', '13700000002');

INSERT INTO t_doctor (id, user_id, dept_id, title, specialty, intro, reg_fee, daily_quota) VALUES
    (1, 2, 1, '主任医师',   '呼吸系统疑难病',         '从医25年，擅长呼吸内科', 15.00, 30),
    (2, 3, 2, '副主任医师', '普外科常见手术',         '从医15年，擅长普外',    12.00, 20);

-- ---------- 用户 + 病人档案 ----------
-- 张三：待审核（用于演示管理员审核）
INSERT INTO t_user (id, username, password, role, status, real_name, phone) VALUES
    (4, 'zhangsan', SHA2('patient123', 256), 'patient', '待审核', '张三', '13800000001');
INSERT INTO t_patient (id, user_id, id_card, gender, age, address, allergy) VALUES
    (1, 4, '110101199001011234', '男', 34, '北京市海淀区某小区', '青霉素过敏');

-- 李四：审核通过(正常)，可用于预约挂号演示
INSERT INTO t_user (id, username, password, role, status, real_name, phone) VALUES
    (5, 'lisi', SHA2('patient123', 256), 'patient', '正常', '李四', '13800000002');
INSERT INTO t_patient (id, user_id, id_card, gender, age, address, allergy) VALUES
    (2, 5, '110101199202022345', '女', 32, '北京市朝阳区某小区', NULL);

-- ---------- 药品 ----------
INSERT INTO t_medicine (id, name, spec, unit, price, stock, status) VALUES
    (1, '阿莫西林胶囊',     '0.25g*24粒', '盒', 18.50, 100, '在用'),
    (2, '布洛芬缓释胶囊',   '0.3g*20粒',  '盒', 22.00, 80,  '在用'),
    (3, '感冒灵颗粒',       '10g*9袋',    '盒', 15.00, 60,  '在用'),
    (4, '维生素C片',        '100片',      '瓶', 8.00,  200, '在用'),
    (5, '头孢克肟分散片',   '0.1g*6片',   '盒', 35.00, 50,  '在用');

-- ---------- 物资 ----------
INSERT INTO t_material (id, name, category, spec, unit, quantity, price) VALUES
    (1, '一次性注射器', '耗材', '5ml',        '支', 200, 1.20),
    (2, '医用口罩',     '耗材', '独立包装',   '只', 500, 0.50),
    (3, '电子体温计',   '设备', 'LED显示',    '台', 10,  45.00);
