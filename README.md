# 心情日记（Mood Diary）

一个前后端分离的情绪日记练习项目，支持日记新增、编辑、删除、标签与搜索筛选，并提供移动端界面。

## 项目结构

```text
moodDiary_0422
├─ src/                      # Spring Boot 后端
├─ pom.xml
└─ diary-frontend/           # Android 前端（Java + Material）
```

## 核心功能

- 日记创建、编辑、删除、列表展示（CRUD）
- 标签输入（1~5 个字）与标签筛选
- 标题/内容/标签关键词搜索
- 同一用户同一天仅允许一篇日记（后端业务约束）
- 点击整张日记卡片进入编辑页（保留编辑按钮）
- 当天已写日记时，点击“写日记”直接进入当天编辑页

---

## 运行环境要求

### 后端

- JDK 11+
- Maven 3.8+
- MySQL 8.x
- IntelliJ IDEA（推荐）

### 前端

- Android Studio（推荐 Giraffe 及以上）
- Android SDK（`compileSdk 34`）
- 模拟器或 Android 真机

---

## 快速开始

## 1）克隆项目

```bash
git clone https://github.com/shell456/moodDiary_0422.git
cd moodDiary_0422
```

## 2）配置数据库

1. 在 MySQL 中创建数据库：

```sql
CREATE DATABASE diary_db DEFAULT CHARACTER SET utf8mb4;
```

2. 修改后端配置文件 `src/main/resources/application.properties`：

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/diary_db?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
spring.datasource.username=root
spring.datasource.password=你的数据库密码
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

> 首次启动后端会自动建表（`ddl-auto=update`）。

## 3）启动后端（Spring Boot）

可选方式：

- 在 IDEA 中运行：`src/main/java/com/example/diary/DiaryApplication.java`
- 或命令行：

```bash
mvn spring-boot:run
```

默认启动地址：`http://localhost:8080`

## 4）启动前端（Android）

1. 用 Android Studio 打开目录：`diary-frontend/`
2. 等待 Gradle 同步完成
3. 运行 `app` 模块到模拟器/真机

---

## 前后端联调说明

- Android 模拟器访问本机后端应使用：`10.0.2.2`
- 本项目前端 Retrofit 默认配置为：`http://10.0.2.2:8080/`

如果你使用真机调试：

- 需将 `DiaryApi` 中 `BASE_URL` 改为你电脑的局域网 IP（例如 `http://192.168.x.x:8080/`）
- 并确保手机与电脑在同一局域网

---

## API 概览

后端前缀：`/api/diaries`

- `POST /api/diaries`：新建日记
- `GET /api/diaries`：获取日记列表（支持 `tag`、`keyword`）
- `GET /api/diaries/{id}`：获取单条日记
- `PUT /api/diaries/{id}`：更新日记
- `DELETE /api/diaries/{id}`：删除日记
- `GET /api/diaries/today`：获取当天日记

---

## 数据库说明

实体核心字段（`diary` 表）：

- `id` 主键
- `title` 标题
- `content` 内容
- `tags` 标签（单个标签）
- `user_id` 用户 ID（当前阶段固定用户）
- `created_time` 创建时间
- `updated_time` 更新时间
- `diary_date` 日记日期

关键约束：

- `(user_id, diary_date)` 唯一约束  
  -> 保证同一用户同一天只能写一篇日记

---

## 示例 SQL（可选）

```sql
USE diary_db;

INSERT INTO diary (title, content, tags, user_id, created_time, updated_time, diary_date) VALUES
('公园散步', '今天在公园慢慢走了一小时，风很轻，心情也跟着安静下来。', '冥想', 1, '2026-04-17 20:15:00', '2026-04-17 20:15:00', '2026-04-17'),
('城市漫游', '周末去了老城区拍照，吃了小吃，和朋友聊了很多近况。', '旅行', 1, '2026-04-18 19:40:00', '2026-04-18 19:40:00', '2026-04-18'),
('项目复盘', '把这周任务做了复盘，明确了下周优先级，效率感提升不少。', '工作', 1, '2026-04-19 22:05:00', '2026-04-19 22:05:00', '2026-04-19')
ON DUPLICATE KEY UPDATE
title = VALUES(title),
content = VALUES(content),
tags = VALUES(tags),
updated_time = VALUES(updated_time);
```

---

## 常见问题

## 1）前端提示网络错误

- 确认后端已启动在 `8080`
- 确认模拟器地址使用 `10.0.2.2`

## 2）SQL 插入报重复键（1062）

- 原因：同一用户同一天已有日记（唯一约束生效）
- 处理：更换日期、删除旧数据，或使用 `ON DUPLICATE KEY UPDATE`

## 3）Android 构建失败（资源相关）

- 清理后重建：

```bash
cd diary-frontend
./gradlew clean assembleDebug
```

Windows 可用：

```bash
gradlew.bat clean assembleDebug
```

---

## 当前进度（课堂汇报可用）

- 已完成：核心日记业务闭环（增删改查）
- 已完成：标签输入 + 标签筛选 + 搜索联动
- 已完成：前后端联调与数据库落库
- 规划中：AI 情绪分析结果可视化、用户体系、多维统计图

---

## 许可

本项目用于学习与课程展示。
