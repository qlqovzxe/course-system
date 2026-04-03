package com.coursesystem.controller.api;

import com.coursesystem.common.Result;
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
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth")
public class AuthApiController {
    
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
    
    @GetMapping("/user-info")
    public Result<Map<String, Object>> getUserInfo(Principal principal) {
        if (principal == null) {
            return Result.error("未登录");
        }
        
        String username = principal.getName();
        User user = userService.findByUsername(username).orElse(null);
        
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        Map<String, Object> data = new HashMap<>();
        data.put("id", user.getId());
        data.put("username", user.getUsername());
        data.put("realName", user.getRealName());
        data.put("role", user.getRole());
        
        String role = user.getRole();
        
        if ("student".equals(role)) {
            Student student = studentService.findById(user.getId()).orElse(null);
            if (student != null) {
                data.put("studentNo", student.getStudentNo());
                data.put("className", student.getClassName());
                data.put("major", student.getMajor());
            }
        } else if ("teacher".equals(role)) {
            Teacher teacher = teacherService.findById(user.getId()).orElse(null);
            if (teacher != null) {
                data.put("teacherNo", teacher.getTeacherNo());
                data.put("title", teacher.getTitle());
                data.put("department", teacher.getDepartment());
            }
        } else if ("admin".equals(role)) {
            Admin admin = adminService.findById(user.getId()).orElse(null);
        }
        
        return Result.success(data);
    }
    
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> getDashboard(Principal principal) {
        if (principal == null) {
            return Result.error("未登录");
        }
        
        String username = principal.getName();
        User user = userService.findByUsername(username).orElse(null);
        
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        Map<String, Object> data = new HashMap<>();
        String role = user.getRole();
        
        if ("student".equals(role)) {
            List<CourseSelection> selections = courseSelectionService.findByStudentIdAndStatus(user.getId(), "approved");
            List<Grade> grades = gradeService.findByStudentId(user.getId());
            List<Course> allCourses = courseService.findAll();
            
            int selectedCount = selections.size();
            BigDecimal totalCredits = selections.stream()
                .map(s -> s.getCourse().getCredit())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            Double avgScore = gradeService.calculateAvgScoreByStudent(user.getId());
            long availableCount = allCourses.stream()
                .filter(c -> c.getCurrentStudents() < c.getMaxStudents())
                .count();
            
            List<Map<String, Object>> hotCourses = allCourses.stream()
                .sorted((a, b) -> b.getCurrentStudents() - a.getCurrentStudents())
                .limit(4)
                .map(this::courseToMap)
                .collect(Collectors.toList());
            
            List<Long> selectedCourseIds = selections.stream()
                .map(s -> s.getCourse().getId())
                .collect(Collectors.toList());
            List<Map<String, Object>> recommendCourses = allCourses.stream()
                .filter(c -> !selectedCourseIds.contains(c.getId()))
                .filter(c -> c.getCurrentStudents() < c.getMaxStudents())
                .limit(4)
                .map(this::courseToMap)
                .collect(Collectors.toList());
            
            data.put("selectedCount", selectedCount);
            data.put("totalCredits", totalCredits);
            data.put("avgScore", avgScore != null ? String.format("%.1f", avgScore) : "暂无");
            data.put("availableCount", availableCount);
            data.put("hotCourses", hotCourses);
            data.put("recommendCourses", recommendCourses);
            
        } else if ("teacher".equals(role)) {
            List<Course> teacherCourses = courseService.findByTeacherId(user.getId());
            data.put("courseCount", teacherCourses.size());
            data.put("totalStudents", teacherCourses.stream().mapToInt(Course::getCurrentStudents).sum());
            
        } else if ("admin".equals(role)) {
            data.put("studentCount", studentService.findAll().size());
            data.put("teacherCount", teacherService.findAll().size());
            data.put("courseCount", courseService.findAll().size());
        }
        
        return Result.success(data);
    }
    
    @PostMapping("/register")
    public Result<Void> register(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String password = params.get("password");
        String realName = params.get("realName");
        String role = params.get("role");
        String studentNo = params.get("studentNo");
        String teacherNo = params.get("teacherNo");
        
        if (userService.existsByUsername(username)) {
            return Result.error("用户名已存在");
        }
        
        String encodedPassword = passwordEncoder.encode(password);
        
        if ("student".equals(role)) {
            if (studentService.existsByStudentNo(studentNo)) {
                return Result.error("学号已存在");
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
                return Result.error("工号已存在");
            }
            Teacher teacher = new Teacher();
            teacher.setUsername(username);
            teacher.setPassword(encodedPassword);
            teacher.setRealName(realName);
            teacher.setRole(role);
            teacher.setTeacherNo(teacherNo);
            teacherService.save(teacher);
        }
        
        return Result.success();
    }
    
    private Map<String, Object> courseToMap(Course course) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", course.getId());
        map.put("courseNo", course.getCourseNo());
        map.put("name", course.getName());
        map.put("credit", course.getCredit());
        map.put("courseType", course.getCourseType());
        map.put("maxStudents", course.getMaxStudents());
        map.put("currentStudents", course.getCurrentStudents());
        map.put("description", course.getDescription());
        if (course.getTeacher() != null) {
            map.put("teacherName", course.getTeacher().getRealName());
        }
        if (course.getCategory() != null) {
            map.put("categoryName", course.getCategory().getName());
        }
        return map;
    }
}
