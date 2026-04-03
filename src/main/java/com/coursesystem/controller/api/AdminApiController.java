package com.coursesystem.controller.api;

import com.coursesystem.common.Result;
import com.coursesystem.entity.Student;
import com.coursesystem.entity.Teacher;
import com.coursesystem.entity.Admin;
import com.coursesystem.service.StudentService;
import com.coursesystem.service.TeacherService;
import com.coursesystem.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
public class AdminApiController {
    
    @Autowired
    private StudentService studentService;
    
    @Autowired
    private TeacherService teacherService;
    
    @Autowired
    private AdminService adminService;
    
    @GetMapping("/students")
    public Result<Map<String, Object>> getStudents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Student> studentPage;
        
        if (keyword != null && !keyword.isEmpty()) {
            studentPage = studentService.search(keyword, pageable);
        } else {
            studentPage = studentService.findAll(pageable);
        }
        
        List<Map<String, Object>> students = studentPage.getContent().stream()
            .map(this::studentToMap)
            .collect(Collectors.toList());
        
        Map<String, Object> data = new HashMap<>();
        data.put("students", students);
        data.put("totalElements", studentPage.getTotalElements());
        data.put("totalPages", studentPage.getTotalPages());
        
        return Result.success(data);
    }
    
    @PostMapping("/students")
    public Result<Void> addStudent(@RequestBody Map<String, Object> params) {
        if (studentService.existsByStudentNo((String) params.get("studentNo"))) {
            return Result.error("学号已存在");
        }
        
        Student student = new Student();
        student.setStudentNo((String) params.get("studentNo"));
        student.setRealName((String) params.get("realName"));
        student.setGender((String) params.get("gender"));
        student.setClassName((String) params.get("className"));
        student.setMajor((String) params.get("major"));
        student.setPhone((String) params.get("phone"));
        student.setEmail((String) params.get("email"));
        
        studentService.save(student);
        return Result.success();
    }
    
    @PutMapping("/students/{id}")
    public Result<Void> updateStudent(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        Student student = studentService.findById(id).orElse(null);
        if (student == null) {
            return Result.error("学生不存在");
        }
        
        student.setRealName((String) params.get("realName"));
        student.setGender((String) params.get("gender"));
        student.setClassName((String) params.get("className"));
        student.setMajor((String) params.get("major"));
        student.setPhone((String) params.get("phone"));
        student.setEmail((String) params.get("email"));
        
        studentService.save(student);
        return Result.success();
    }
    
    @DeleteMapping("/students/{id}")
    public Result<Void> deleteStudent(@PathVariable Long id) {
        studentService.deleteById(id);
        return Result.success();
    }
    
    @GetMapping("/teachers")
    public Result<Map<String, Object>> getTeachers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Teacher> teacherPage;
        
        if (keyword != null && !keyword.isEmpty()) {
            teacherPage = teacherService.search(keyword, pageable);
        } else {
            teacherPage = teacherService.findAll(pageable);
        }
        
        List<Map<String, Object>> teachers = teacherPage.getContent().stream()
            .map(this::teacherToMap)
            .collect(Collectors.toList());
        
        Map<String, Object> data = new HashMap<>();
        data.put("teachers", teachers);
        data.put("totalElements", teacherPage.getTotalElements());
        data.put("totalPages", teacherPage.getTotalPages());
        
        return Result.success(data);
    }
    
    @PostMapping("/teachers")
    public Result<Void> addTeacher(@RequestBody Map<String, Object> params) {
        if (teacherService.existsByTeacherNo((String) params.get("teacherNo"))) {
            return Result.error("工号已存在");
        }
        
        Teacher teacher = new Teacher();
        teacher.setTeacherNo((String) params.get("teacherNo"));
        teacher.setRealName((String) params.get("realName"));
        teacher.setGender((String) params.get("gender"));
        teacher.setTitle((String) params.get("title"));
        teacher.setDepartment((String) params.get("department"));
        teacher.setPhone((String) params.get("phone"));
        teacher.setEmail((String) params.get("email"));
        
        teacherService.save(teacher);
        return Result.success();
    }
    
    @PutMapping("/teachers/{id}")
    public Result<Void> updateTeacher(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        Teacher teacher = teacherService.findById(id).orElse(null);
        if (teacher == null) {
            return Result.error("教师不存在");
        }
        
        teacher.setRealName((String) params.get("realName"));
        teacher.setGender((String) params.get("gender"));
        teacher.setTitle((String) params.get("title"));
        teacher.setDepartment((String) params.get("department"));
        teacher.setPhone((String) params.get("phone"));
        teacher.setEmail((String) params.get("email"));
        
        teacherService.save(teacher);
        return Result.success();
    }
    
    @DeleteMapping("/teachers/{id}")
    public Result<Void> deleteTeacher(@PathVariable Long id) {
        teacherService.deleteById(id);
        return Result.success();
    }
    
    private Map<String, Object> studentToMap(Student student) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", student.getId());
        map.put("studentNo", student.getStudentNo());
        map.put("realName", student.getRealName());
        map.put("gender", student.getGender());
        map.put("className", student.getClassName());
        map.put("major", student.getMajor());
        map.put("phone", student.getPhone());
        map.put("email", student.getEmail());
        return map;
    }
    
    private Map<String, Object> teacherToMap(Teacher teacher) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", teacher.getId());
        map.put("teacherNo", teacher.getTeacherNo());
        map.put("realName", teacher.getRealName());
        map.put("gender", teacher.getGender());
        map.put("title", teacher.getTitle());
        map.put("department", teacher.getDepartment());
        map.put("phone", teacher.getPhone());
        map.put("email", teacher.getEmail());
        return map;
    }
}
