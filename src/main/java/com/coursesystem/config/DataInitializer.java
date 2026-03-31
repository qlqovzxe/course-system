package com.coursesystem.config;

import com.coursesystem.entity.*;
import com.coursesystem.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private TeacherRepository teacherRepository;
    
    @Autowired
    private AdminRepository adminRepository;
    
    @Autowired
    private CourseCategoryRepository categoryRepository;
    
    @Autowired
    private ClassroomRepository classroomRepository;
    
    @Autowired
    private CourseRepository courseRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (userRepository.count() == 0) {
            initAdmin();
            initTeachers();
            initStudents();
            initCategories();
            initClassrooms();
        }
        if (courseRepository.count() == 0) {
            initCourses();
        }
    }
    
    private void initAdmin() {
        Admin admin = new Admin();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setRole("admin");
        admin.setRealName("系统管理员");
        admin.setEmail("admin@school.edu.cn");
        admin.setPhone("13800000001");
        admin.setDepartment("教务处");
        admin.setPosition("系统管理员");
        adminRepository.save(admin);
    }
    
    private void initTeachers() {
        Teacher t1 = new Teacher();
        t1.setUsername("teacher001");
        t1.setPassword(passwordEncoder.encode("teacher123"));
        t1.setRole("teacher");
        t1.setRealName("张教授");
        t1.setEmail("zhang@school.edu.cn");
        t1.setPhone("13800000002");
        t1.setTeacherNo("T001");
        t1.setGender("男");
        t1.setDepartment("计算机学院");
        t1.setTitle("教授");
        t1.setEducation("博士");
        teacherRepository.save(t1);
        
        Teacher t2 = new Teacher();
        t2.setUsername("teacher002");
        t2.setPassword(passwordEncoder.encode("teacher123"));
        t2.setRole("teacher");
        t2.setRealName("李副教授");
        t2.setEmail("li@school.edu.cn");
        t2.setPhone("13800000003");
        t2.setTeacherNo("T002");
        t2.setGender("女");
        t2.setDepartment("计算机学院");
        t2.setTitle("副教授");
        t2.setEducation("博士");
        teacherRepository.save(t2);
        
        Teacher t3 = new Teacher();
        t3.setUsername("teacher003");
        t3.setPassword(passwordEncoder.encode("teacher123"));
        t3.setRole("teacher");
        t3.setRealName("王讲师");
        t3.setEmail("wang@school.edu.cn");
        t3.setPhone("13800000004");
        t3.setTeacherNo("T003");
        t3.setGender("男");
        t3.setDepartment("数学学院");
        t3.setTitle("讲师");
        t3.setEducation("硕士");
        teacherRepository.save(t3);
    }
    
    private void initStudents() {
        Student s1 = new Student();
        s1.setUsername("student001");
        s1.setPassword(passwordEncoder.encode("student123"));
        s1.setRole("student");
        s1.setRealName("张三");
        s1.setEmail("zhangsan@stu.school.edu.cn");
        s1.setPhone("13900000001");
        s1.setStudentNo("S2021001");
        s1.setGender("男");
        s1.setClassName("计科2101班");
        s1.setMajor("计算机科学与技术");
        s1.setDepartment("计算机学院");
        studentRepository.save(s1);
        
        Student s2 = new Student();
        s2.setUsername("student002");
        s2.setPassword(passwordEncoder.encode("student123"));
        s2.setRole("student");
        s2.setRealName("李四");
        s2.setEmail("lisi@stu.school.edu.cn");
        s2.setPhone("13900000002");
        s2.setStudentNo("S2021002");
        s2.setGender("女");
        s2.setClassName("计科2101班");
        s2.setMajor("计算机科学与技术");
        s2.setDepartment("计算机学院");
        studentRepository.save(s2);
        
        Student s3 = new Student();
        s3.setUsername("student003");
        s3.setPassword(passwordEncoder.encode("student123"));
        s3.setRole("student");
        s3.setRealName("王五");
        s3.setEmail("wangwu@stu.school.edu.cn");
        s3.setPhone("13900000003");
        s3.setStudentNo("S2021003");
        s3.setGender("男");
        s3.setClassName("软工2101班");
        s3.setMajor("软件工程");
        s3.setDepartment("计算机学院");
        studentRepository.save(s3);
    }
    
    private void initCategories() {
        String[][] categories = {
            {"计算机科学", "计算机相关专业课程", "1"},
            {"数学类", "数学基础课程", "2"},
            {"外语类", "外语学习课程", "3"},
            {"通识教育", "通识选修课程", "4"},
            {"体育类", "体育健康课程", "5"}
        };
        
        for (String[] cat : categories) {
            CourseCategory category = new CourseCategory();
            category.setName(cat[0]);
            category.setDescription(cat[1]);
            category.setSort(Integer.parseInt(cat[2]));
            categoryRepository.save(category);
        }
    }
    
    private void initClassrooms() {
        String[][] rooms = {
            {"A101", "教学楼A", "60", "投影仪、空调、音响", "多媒体教室"},
            {"A102", "教学楼A", "45", "投影仪、空调", "普通教室"},
            {"A201", "教学楼A", "80", "投影仪、空调、音响、录播设备", "多媒体教室"},
            {"B101", "教学楼B", "50", "投影仪、空调", "普通教室"},
            {"B102", "教学楼B", "50", "投影仪、空调", "普通教室"},
            {"C101", "实验楼C", "40", "电脑40台、空调", "计算机房"},
            {"C102", "实验楼C", "40", "电脑40台、空调", "计算机房"}
        };
        
        for (String[] room : rooms) {
            Classroom classroom = new Classroom();
            classroom.setRoomNo(room[0]);
            classroom.setBuilding(room[1]);
            classroom.setCapacity(Integer.parseInt(room[2]));
            classroom.setFacilities(room[3]);
            classroom.setRoomType(room[4]);
            classroomRepository.save(classroom);
        }
    }
    
    private void initCourses() {
        List<Teacher> teachers = teacherRepository.findAll();
        List<Classroom> classrooms = classroomRepository.findAll();
        List<CourseCategory> categories = categoryRepository.findAll();
        
        if (teachers.isEmpty() || classrooms.isEmpty() || categories.isEmpty()) {
            return;
        }
        
        String[][] courses = {
            {"CS001", "数据结构与算法", "计算机科学", "必修", "4", "60", "周一 1-2节", "本课程系统介绍数据结构的基本概念、常用数据结构及其实现方法，包括线性表、栈、队列、树、图等，以及排序、查找等基本算法。通过本课程学习，学生将掌握数据组织和处理的基本方法，为后续课程打下坚实基础。"},
            {"CS002", "计算机网络", "计算机科学", "必修", "3", "50", "周二 3-4节", "本课程介绍计算机网络的基本原理和技术，包括网络体系结构、物理层、数据链路层、网络层、传输层和应用层协议等内容。通过学习，学生将理解网络通信原理，掌握网络配置和故障排除技能。"},
            {"CS003", "操作系统原理", "计算机科学", "必修", "4", "55", "周三 1-2节", "本课程介绍操作系统的基本原理和核心概念，包括进程管理、内存管理、文件系统、I/O管理等。通过理论学习和实践操作，学生将深入理解计算机系统的工作原理。"},
            {"CS004", "数据库系统原理", "计算机科学", "必修", "3", "50", "周四 3-4节", "本课程介绍数据库系统的基本原理和设计方法，包括关系模型、SQL语言、数据库设计、事务处理、并发控制等。学生将掌握数据库的设计、实现和管理技能。"},
            {"CS005", "软件工程", "计算机科学", "必修", "3", "45", "周五 1-2节", "本课程介绍软件开发的基本原理和方法，包括需求分析、系统设计、编码实现、测试维护等软件生命周期各阶段的主要活动和技术方法。培养学生软件项目管理和团队协作能力。"},
            {"CS006", "Java程序设计", "计算机科学", "选修", "3", "40", "周一 3-4节", "本课程系统介绍Java语言的基础语法、面向对象编程思想、集合框架、异常处理、多线程编程等内容。通过实践项目，学生将掌握Java应用开发技能。"},
            {"CS007", "Python数据分析", "计算机科学", "选修", "2", "35", "周二 1-2节", "本课程介绍Python语言在数据分析领域的应用，包括NumPy、Pandas、Matplotlib等常用库的使用，数据清洗、数据可视化等数据分析技术。"},
            {"CS008", "人工智能导论", "计算机科学", "选修", "2", "40", "周三 3-4节", "本课程介绍人工智能的基本概念、发展历史和主要技术，包括机器学习、深度学习、自然语言处理等前沿领域。帮助学生了解AI技术及其应用场景。"},
            {"MATH001", "高等数学", "数学类", "必修", "5", "80", "周一 1-2节", "本课程是理工科学生必修的基础课程，内容包括极限、导数、积分、级数、微分方程等。培养学生的数学思维和解决实际问题的能力。"},
            {"MATH002", "线性代数", "数学类", "必修", "3", "60", "周二 3-4节", "本课程介绍线性代数的基本理论和方法，包括行列式、矩阵、向量空间、线性变换、特征值与特征向量等内容。为后续专业课程提供数学基础。"},
            {"MATH003", "概率论与数理统计", "数学类", "必修", "3", "55", "周四 1-2节", "本课程介绍概率论和数理统计的基本概念和方法，包括随机事件与概率、随机变量、统计推断等内容。培养学生的数据分析能力。"},
            {"ENG001", "大学英语", "外语类", "必修", "4", "70", "周一 3-4节", "本课程旨在提高学生的英语综合应用能力，包括听、说、读、写、译等方面。通过系统的语言训练，培养学生的跨文化交际能力。"},
            {"ENG002", "英语口语", "外语类", "选修", "2", "40", "周三 1-2节", "本课程侧重于英语口语表达能力的培养，通过情景对话、演讲训练、小组讨论等形式，提高学生的英语口语流利度和准确性。"},
            {"PE001", "体育与健康", "体育类", "必修", "1", "60", "周五 3-4节", "本课程旨在增强学生体质，培养运动技能和健康意识。内容包括田径、球类、健身操等多种运动项目，帮助学生养成终身运动的习惯。"},
            {"GEN001", "大学生职业规划", "通识教育", "选修", "1", "50", "周四 5-6节", "本课程帮助学生了解职业发展规律，掌握职业规划方法，提高就业竞争力。内容包括自我认知、职业探索、求职技巧、职场适应等。"}
        };
        
        int teacherIndex = 0;
        int classroomIndex = 0;
        
        for (String[] c : courses) {
            Course course = new Course();
            course.setCourseNo(c[0]);
            course.setName(c[1]);
            
            for (CourseCategory cat : categories) {
                if (cat.getName().equals(c[2])) {
                    course.setCategory(cat);
                    break;
                }
            }
            
            course.setCourseType(c[3]);
            course.setCredit(new BigDecimal(c[4]));
            course.setMaxStudents(Integer.parseInt(c[5]));
            course.setCurrentStudents(0);
            course.setWeekDay(c[6].substring(0, 2));
            course.setTimeSlot(c[6].substring(3));
            course.setDescription(c[7]);
            
            course.setTeacher(teachers.get(teacherIndex % teachers.size()));
            teacherIndex++;
            
            course.setClassroom(classrooms.get(classroomIndex % classrooms.size()));
            classroomIndex++;
            
            course.setStatus(1);
            courseRepository.save(course);
        }
    }
}
