-- 创建数据库
CREATE DATABASE IF NOT EXISTS course_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE course_system;

-- 用户基础表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    real_name VARCHAR(50),
    email VARCHAR(100),
    phone VARCHAR(20),
    avatar VARCHAR(255),
    status INT DEFAULT 1,
    create_time DATETIME,
    update_time DATETIME
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 学生表
CREATE TABLE IF NOT EXISTS student (
    id BIGINT PRIMARY KEY,
    student_no VARCHAR(30) UNIQUE,
    gender VARCHAR(10),
    birth_date DATE,
    class_name VARCHAR(50),
    major VARCHAR(50),
    department VARCHAR(30),
    address VARCHAR(255)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 教师表
CREATE TABLE IF NOT EXISTS teacher (
    id BIGINT PRIMARY KEY,
    teacher_no VARCHAR(30) UNIQUE,
    gender VARCHAR(10),
    birth_date DATE,
    department VARCHAR(50),
    title VARCHAR(30),
    education VARCHAR(100),
    introduction TEXT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 管理员表
CREATE TABLE IF NOT EXISTS admin (
    id BIGINT PRIMARY KEY,
    department VARCHAR(50),
    position VARCHAR(30)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 课程分类表
CREATE TABLE IF NOT EXISTS course_category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    description VARCHAR(200),
    sort INT,
    status INT DEFAULT 1,
    create_time DATETIME,
    update_time DATETIME
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 教室表
CREATE TABLE IF NOT EXISTS classroom (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    room_no VARCHAR(30) NOT NULL UNIQUE,
    building VARCHAR(50),
    capacity INT,
    facilities VARCHAR(200),
    room_type VARCHAR(20),
    status INT DEFAULT 1,
    remark VARCHAR(255),
    create_time DATETIME,
    update_time DATETIME
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 课程表
CREATE TABLE IF NOT EXISTS course (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_no VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    category_id BIGINT,
    teacher_id BIGINT,
    classroom_id BIGINT,
    credit DECIMAL(3,1),
    hours INT,
    course_type VARCHAR(20),
    max_students INT,
    current_students INT DEFAULT 0,
    semester VARCHAR(20),
    week_day VARCHAR(20),
    time_slot VARCHAR(20),
    description TEXT,
    status INT DEFAULT 1,
    create_time DATETIME,
    update_time DATETIME
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 选课表
CREATE TABLE IF NOT EXISTS course_selection (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    semester VARCHAR(20),
    status VARCHAR(20),
    select_time DATETIME,
    cancel_time DATETIME,
    remark VARCHAR(255)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 成绩表
CREATE TABLE IF NOT EXISTS grade (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    teacher_id BIGINT,
    usual_score DECIMAL(5,2),
    exam_score DECIMAL(5,2),
    total_score DECIMAL(5,2),
    grade_level VARCHAR(10),
    semester VARCHAR(20),
    academic_year VARCHAR(20),
    remark VARCHAR(255),
    create_time DATETIME,
    update_time DATETIME
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 课表安排表
CREATE TABLE IF NOT EXISTS schedule (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_id BIGINT NOT NULL,
    classroom_id BIGINT,
    teacher_id BIGINT,
    semester VARCHAR(20),
    week_day VARCHAR(10),
    time_slot VARCHAR(20),
    start_week VARCHAR(20),
    end_week VARCHAR(20),
    remark VARCHAR(255),
    create_time DATETIME,
    update_time DATETIME
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 插入管理员数据 (密码: admin123)
INSERT INTO sys_user (username, password, role, real_name, email, phone, status) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'admin', '系统管理员', 'admin@school.edu.cn', '13800000001', 1);
INSERT INTO admin (id, department, position) VALUES (LAST_INSERT_ID(), '教务处', '系统管理员');

-- 插入教师数据 (密码: teacher123)
INSERT INTO sys_user (username, password, role, real_name, email, phone, status) VALUES
('teacher001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'teacher', '张教授', 'zhang@school.edu.cn', '13800000002', 1);
INSERT INTO teacher (id, teacher_no, gender, department, title, education) VALUES (LAST_INSERT_ID(), 'T001', '男', '计算机学院', '教授', '博士');

INSERT INTO sys_user (username, password, role, real_name, email, phone, status) VALUES
('teacher002', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'teacher', '李副教授', 'li@school.edu.cn', '13800000003', 1);
INSERT INTO teacher (id, teacher_no, gender, department, title, education) VALUES (LAST_INSERT_ID(), 'T002', '女', '计算机学院', '副教授', '博士');

INSERT INTO sys_user (username, password, role, real_name, email, phone, status) VALUES
('teacher003', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'teacher', '王讲师', 'wang@school.edu.cn', '13800000004', 1);
INSERT INTO teacher (id, teacher_no, gender, department, title, education) VALUES (LAST_INSERT_ID(), 'T003', '男', '数学学院', '讲师', '硕士');

-- 插入学生数据 (密码: student123)
INSERT INTO sys_user (username, password, role, real_name, email, phone, status) VALUES
('student001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'student', '张三', 'zhangsan@stu.school.edu.cn', '13900000001', 1);
INSERT INTO student (id, student_no, gender, class_name, major, department) VALUES (LAST_INSERT_ID(), 'S2021001', '男', '计科2101班', '计算机科学与技术', '计算机学院');

INSERT INTO sys_user (username, password, role, real_name, email, phone, status) VALUES
('student002', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'student', '李四', 'lisi@stu.school.edu.cn', '13900000002', 1);
INSERT INTO student (id, student_no, gender, class_name, major, department) VALUES (LAST_INSERT_ID(), 'S2021002', '女', '计科2101班', '计算机科学与技术', '计算机学院');

INSERT INTO sys_user (username, password, role, real_name, email, phone, status) VALUES
('student003', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'student', '王五', 'wangwu@stu.school.edu.cn', '13900000003', 1);
INSERT INTO student (id, student_no, gender, class_name, major, department) VALUES (LAST_INSERT_ID(), 'S2021003', '男', '软工2101班', '软件工程', '计算机学院');

-- 插入课程分类
INSERT INTO course_category (name, description, sort, status) VALUES
('计算机科学', '计算机相关专业课程', 1, 1),
('数学类', '数学基础课程', 2, 1),
('外语类', '外语学习课程', 3, 1),
('通识教育', '通识选修课程', 4, 1),
('体育类', '体育健康课程', 5, 1);

-- 插入教室
INSERT INTO classroom (room_no, building, capacity, facilities, room_type, status) VALUES
('A101', '教学楼A', 60, '投影仪、空调、音响', '多媒体教室', 1),
('A102', '教学楼A', 45, '投影仪、空调', '普通教室', 1),
('A201', '教学楼A', 80, '投影仪、空调、音响、录播设备', '多媒体教室', 1),
('B101', '教学楼B', 50, '投影仪、空调', '普通教室', 1),
('B102', '教学楼B', 50, '投影仪、空调', '普通教室', 1),
('C101', '实验楼C', 40, '电脑40台、空调', '计算机房', 1),
('C102', '实验楼C', 40, '电脑40台、空调', '计算机房', 1);

-- 插入课程
INSERT INTO course (course_no, name, category_id, teacher_id, classroom_id, credit, hours, course_type, max_students, current_students, semester, week_day, time_slot, description, status) VALUES
('CS001', 'Java程序设计', 1, 2, 1, 4.0, 64, '必修', 60, 0, '2023-2024-2', '周一', '第1-2节', 'Java面向对象程序设计基础', 1),
('CS002', '数据结构', 1, 3, 2, 4.0, 64, '必修', 45, 0, '2023-2024-2', '周二', '第3-4节', '数据结构与算法', 1),
('CS003', '数据库原理', 1, 4, 3, 3.0, 48, '必修', 80, 0, '2023-2024-2', '周三', '第1-2节', '数据库系统原理', 1),
('CS004', 'Web前端开发', 1, 5, 6, 3.0, 48, '选修', 40, 0, '2023-2024-2', '周四', '第5-6节', 'HTML/CSS/JavaScript前端开发', 1),
('MATH001', '高等数学', 2, 6, 4, 5.0, 80, '必修', 50, 0, '2023-2024-2', '周一', '第3-4节', '高等数学A', 1),
('MATH002', '线性代数', 2, 6, 5, 3.0, 48, '必修', 50, 0, '2023-2024-2', '周五', '第1-2节', '线性代数基础', 1);
