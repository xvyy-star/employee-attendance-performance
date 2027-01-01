# 企业员工考勤与绩效管理系统

基于 Spring Boot 和 Vue 3 的前后端分离应用，包含员工端、管理端和后端服务。

## 功能范围

- 人员与部门管理、账号与角色管理。
- 考勤、请假、加班、报销、差旅和补贴申请。
- 绩效计划、绩效评价、申诉与薪资管理。
- 公告、轮播图、业务统计与数据导出。

## 角色划分

- `ADMIN`：管理账号、角色与系统内容；全局业务数据只读。
- `HR`：人员、部门、考勤规则、薪资及人事报表。
- `DEPT_MANAGER`：本部门业务管理与审批。
- `EMPLOYEE`：个人业务与申请。

申请审批由同部门另一位经理执行，申请人与审批人分离。

## 技术栈与目录

- `myproject/`：Spring Boot 2.7、MyBatis-Plus、MySQL、Redis、Sa-Token、Netty。
- `vue/`：员工端，Vue 3、Vite、Ant Design Vue、Pinia。
- `behind/`：管理端，Vue 3、Vite、Ant Design Vue。

## 页面预览

### 数据统计看板
![数据统计看板](docs/screenshots/dashboard.png)

### 考勤记录
![考勤记录](docs/screenshots/attendance-records.png)

### 异常考勤对账
![异常考勤对账](docs/screenshots/attendance-exceptions.png)

### 请假申请列表
![请假申请列表](docs/screenshots/leave-requests.png)

### 绩效计划详情
![绩效计划详情](docs/screenshots/performance-plan.png)

### 薪资详情
![薪资详情](docs/screenshots/salary-details.png)

### 员工端登录
![员工端登录](docs/screenshots/employee-login.png)

### 员工端考勤
![员工端考勤](docs/screenshots/employee-attendance.png)

### 管理端登录
![管理端登录](docs/screenshots/management-login.png)

## 本地运行

准备 JDK、Maven、Node.js、MySQL 和 Redis。后端编译目标为 Java 8。

1. 将 `myproject/src/main/resources/application-dev.example.yml` 复制为同目录的 `application-dev.yml`，填写数据库、Redis 与邮件配置。
2. 准备与实体及 Mapper 对应的数据库表。仓库不包含业务数据库转储；`db/migration/` 中的 SQL 为增量脚本，不是完整初始化脚本。
3. 在 `myproject/` 执行 `mvn spring-boot:run`，后端默认端口为 `7003`，WebSocket 端口为 `10086`。
4. 在两个前端目录分别将 `.env.example` 复制为 `.env.development`，执行 `npm ci` 和 `npm run dev`。访问地址以 Vite 输出为准。

管理员初始化脚本为 `myproject/scripts/initialize-admin.mjs`，通过 `MYSQL_PWD`、`ADMIN_INITIAL_PASSWORD`、`MYSQL_BIN`、`DB_HOST`、`DB_USER`、`DB_NAME` 配置，在后端目录运行。初始密码由部署者设置。

## 构建与测试

后端：在 `myproject/` 执行 `mvn test` 或 `mvn package`。

前端：在 `vue/` 和 `behind/` 分别执行 `npm run build`。

本地凭据、上传内容、数据库转储、构建产物与依赖目录不纳入版本管理。
