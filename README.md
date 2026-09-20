# 校医院预约管理系统

基于 Spring Boot + MyBatis + MySQL + Vue 3 的校医院预约挂号与就诊管理系统。

---

## 一、系统简介

本系统面向校医院预约挂号业务，为**病人、医生、管理员**三类角色提供完整的线上服务：

- **病人**：注册登录、浏览科室与医生、在线预约挂号、在线缴费、查询电子病历与检查报告
- **医生**：接诊叫号、查看预约病人信息、记录电子病历、开具检查与处方
- **管理员**：用户账号管理与审核、科室与医生管理、预约与就诊记录管理、药品与物资管理

系统共实现 **6 大业务模块、11 个功能点**。

---

## 二、技术栈

| 层次 | 技术 |
| --- | --- |
| 后端 | Spring Boot 4.1.1 + Spring MVC + MyBatis 4.1.0 |
| 数据库 | MySQL 8.4（14 张数据表） |
| 前端 | Vue 3.5 + Vue Router + Pinia + Axios，Vite 构建 |
| 语言 | Java 21 |
| 构建 | Maven（后端）、npm/Vite（前端） |
| 部署 | 单体单端口部署（前端构建产物由后端托管，统一 8080 端口） |

---

## 三、运行环境

- JDK 21 或以上
- MySQL 8.0 或以上
- （仅前端二次开发时需要）Node.js 18 或以上

---

## 四、运行步骤

### 1. 准备数据库

确保本机 MySQL 服务已启动。

数据库无需手动创建：系统启动时会自动创建数据库 `campus_hospital`，
并执行 `schema.sql` 建表、`data.sql` 写入初始数据。

通过环境变量 `DB_PASSWORD` 指定数据库密码，或在
`src/main/resources/application.properties` 中调整数据库连接信息：

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/campus_hospital?...
spring.datasource.username=root
spring.datasource.password=${DB_PASSWORD:your_password}
```

### 2. 启动系统

在项目根目录执行：

```bash
# 方式一：Maven 插件启动
mvn spring-boot:run

# 方式二：先打包再运行
mvn clean package -DskipTests
java -jar target/campus-hospital-appointment-0.0.1-SNAPSHOT.jar
```

启动成功后，浏览器访问：

```
http://localhost:8080
```

### 3. 本地演示账号

> 以下账号及初始数据均为虚构演示数据，仅供本地运行与功能测试使用。

| 角色 | 用户名 | 密码 | 说明 |
| --- | --- | --- | --- |
| 管理员 | admin | admin123 | 用户审核、科室医生管理、药品物资管理 |
| 医生 | doctor1 | doctor123 | 王伟，内科，主任医师 |
| 医生 | doctor2 | doctor123 | 李娜，外科，副主任医师 |
| 病人 | lisi | patient123 | 李四，已审核通过，可正常预约 |
| 病人 | zhangsan | patient123 | 张三，待审核状态，用于演示审核流程 |

---

## 五、目录结构

```
campus-hospital-appointment/
├── src/main/java/com/campus/
│   ├── entity/          实体类（14 个，对应 14 张数据表）
│   ├── mapper/          数据访问接口（MyBatis 注解式，14 个）
│   ├── service/         业务逻辑层（8 个服务类）
│   ├── controller/      控制层（8 个控制器，共 54 个接口）
│   ├── dto/             数据传输对象
│   └── common/          公共组件（统一响应、异常处理、工具类、常量）
├── src/main/resources/
│   ├── application.properties   配置文件
│   ├── schema.sql               数据库建表脚本（14 张表）
│   ├── data.sql                 初始数据脚本
│   └── static/                  前端构建产物（由后端托管）
├── frontend/            前端源码（Vue 3 工程）
│   ├── src/views/       页面组件（13 个业务页面）
│   ├── src/router/      路由配置
│   ├── src/stores/      状态管理
│   └── vite.config.js   构建配置
└── pom.xml              Maven 配置
```

---

## 六、数据库结构

系统共 14 张数据表：

| 序号 | 表名 | 说明 |
| --- | --- | --- |
| 1 | t_user | 用户表（病人/医生/管理员登录与身份） |
| 2 | t_patient | 病人信息表 |
| 3 | t_doctor | 医生信息表 |
| 4 | t_department | 科室表 |
| 5 | t_appointment | 预约单表 |
| 6 | t_visit | 就诊记录表 |
| 7 | t_medical_record | 电子病历表 |
| 8 | t_check_report | 检查报告表 |
| 9 | t_prescription | 处方表 |
| 10 | t_prescription_item | 处方明细表 |
| 11 | t_medicine | 药品表 |
| 12 | t_material | 物资表 |
| 13 | t_payment | 缴费单表 |
| 14 | t_payment_item | 缴费明细表 |

完整的表结构与字段定义见 `src/main/resources/schema.sql`。

---

## 七、前端二次开发（可选）

前端源码位于 `frontend/` 目录。若需修改前端：

```bash
cd frontend
npm install          # 首次运行需安装依赖
npm run dev          # 开发模式，访问 http://localhost:5173
npm run build        # 构建，产物输出到 dist/
```

构建完成后，将 `dist/` 内容复制到 `src/main/resources/static/`，
重新打包后端即可生效。

---

## 八、说明

- 系统启动时会重建数据表并写入初始数据，便于演示与测试；
  如需保留运行数据，请将 `application.properties` 中的
  `spring.sql.init.mode` 改为 `never`。
