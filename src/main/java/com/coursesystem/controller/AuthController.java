package com.coursesystem.controller;

import com.coursesystem.entity.Student;
import com.coursesystem.entity.Teacher;
import com.coursesystem.entity.Admin;
import com.coursesystem.entity.User;
import com.coursesystem.entity.Course;
import com.coursesystem.entity.CourseSelection;
import com.coursesystem.entity.Grade;
import com.coursesystem.service.StudentService;
import com.coursesystem.service.TeacherService;
import com.coursesystem.service.AdminService;
import com.coursesystem.service.UserService;
import com.coursesystem.service.CourseService;
import com.coursesystem.service.CourseSelectionService;
import com.coursesystem.service.GradeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.security.Principal;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Controller
public class AuthController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private StudentService studentService;
    
    @Autowired
    private TeacherService teacherService;
    
    @Autowired
    private AdminService adminService;
    
    @Autowired
    private CourseService courseService;
    
    @Autowired
    private CourseSelectionService courseSelectionService;
    
    @Autowired
    private GradeService gradeService;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @GetMapping("/login")
    public String login() {
        return "login";
    }
    
    @GetMapping("/index")
    public String index(Principal principal, Model model) {
        String username = principal.getName();
        User user = userService.findByUsername(username).orElse(null);
        
        if (user != null) {
            model.addAttribute("user", user);
            String role = user.getRole();
            
            if ("student".equals(role)) {
                Student student = studentService.findById(user.getId()).orElse(null);
                model.addAttribute("student", student);
                
                // 学生统计数据
                List<CourseSelection> selections = courseSelectionService.findByStudentIdAndStatus(user.getId(), "approved");
                List<Grade> grades = gradeService.findByStudentId(user.getId());
                
                // 已选课程数
                int selectedCount = selections.size();
                model.addAttribute("selectedCount", selectedCount);
                
                // 已获学分
                BigDecimal totalCredits = selections.stream()
                    .map(s -> s.getCourse().getCredit())
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                model.addAttribute("totalCredits", totalCredits);
                
                // 平均成绩
                Double avgScore = gradeService.calculateAvgScoreByStudent(user.getId());
                model.addAttribute("avgScore", avgScore != null ? String.format("%.1f", avgScore) : "暂无");
                
                // 可选课程数
                List<Course> allCourses = courseService.findAll();
                long availableCount = allCourses.stream()
                    .filter(c -> c.getCurrentStudents() < c.getMaxStudents())
                    .count();
                model.addAttribute("availableCount", availableCount);
                
                // 热门课程（按选课人数排序，取前4）
                List<Course> hotCourses = allCourses.stream()
                    .sorted((a, b) -> b.getCurrentStudents() - a.getCurrentStudents())
                    .limit(4)
                    .collect(Collectors.toList());
                model.addAttribute("hotCourses", hotCourses);
                
                // 推荐课程（随机推荐未选的课程）
                List<Long> selectedCourseIds = selections.stream()
                    .map(s -> s.getCourse().getId())
                    .collect(Collectors.toList());
                List<Course> recommendCourses = allCourses.stream()
                    .filter(c -> !selectedCourseIds.contains(c.getId()))
                    .filter(c -> c.getCurrentStudents() < c.getMaxStudents())
                    .limit(4)
                    .collect(Collectors.toList());
                model.addAttribute("recommendCourses", recommendCourses);
                
            } else if ("teacher".equals(role)) {
                Teacher teacher = teacherService.findById(user.getId()).orElse(null);
                model.addAttribute("teacher", teacher);
                
                // 教师统计数据
                List<Course> teacherCourses = courseService.findByTeacherId(user.getId());
                model.addAttribute("courseCount", teacherCourses.size());
                
                int totalStudents = teacherCourses.stream()
                    .mapToInt(Course::getCurrentStudents)
                    .sum();
                model.addAttribute("totalStudents", totalStudents);
                
            } else if ("admin".equals(role)) {
                Admin admin = adminService.findById(user.getId()).orElse(null);
                model.addAttribute("admin", admin);
                
                // 管理员统计数据
                model.addAttribute("studentCount", studentService.findAll().size());
                model.addAttribute("teacherCount", teacherService.findAll().size());
                model.addAttribute("courseCount", courseService.findAll().size());
            }
        }
        
        return "index";
    }
    
    @GetMapping("/register")
    public String registerForm() {
        return "register";
    }
    
    @PostMapping("/register")
    public String register(@RequestParam String username,
                          @RequestParam String password,
                          @RequestParam String realName,
                          @RequestParam String role,
                          @RequestParam(required = false) String studentNo,
                          @RequestParam(required = false) String teacherNo,
                          RedirectAttributes redirectAttributes) {
        
        if (userService.existsByUsername(username)) {
            redirectAttributes.addFlashAttribute("error", "用户名已存在");
            return "redirect:/register";
        }
        
        String encodedPassword = passwordEncoder.encode(password);
        
        if ("student".equals(role)) {
            if (studentService.existsByStudentNo(studentNo)) {
                redirectAttributes.addFlashAttribute("error", "学号已存在");
                return "redirect:/register";
            }
            Student student = new Student();
            student.setUsername(username);
            student.setPassword(encodedPassword);
            student.setRealName(realName);
            student.setRole(role);
            student.setStudentNo(studentNo);
            studentService.save(student);
        } else if ("teacher".equals(role)) {
            if (teacherService.existsByTeacherNo(teacherNo)) {
                redirectAttributes.addFlashAttribute("error", "工号已存在");
                return "redirect:/register";
            }
            Teacher teacher = new Teacher();
            teacher.setUsername(username);
            teacher.setPassword(encodedPassword);
            teacher.setRealName(realName);
            teacher.setRole(role);
            teacher.setTeacherNo(teacherNo);
            teacherService.save(teacher);
        }
        
        redirectAttributes.addFlashAttribute("success", "注册成功，请登录");
        return "redirect:/login";
    }
    
    @GetMapping("/")
    public String root() {
        return "redirect:/login";
    }
}
