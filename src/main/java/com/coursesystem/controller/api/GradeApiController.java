package com.coursesystem.controller.api;

import com.coursesystem.common.Result;
import com.coursesystem.entity.Grade;
import com.coursesystem.entity.Student;
import com.coursesystem.entity.Teacher;
import com.coursesystem.service.GradeService;
import com.coursesystem.service.StudentService;
import com.coursesystem.service.TeacherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;
import java.math.BigDecimal;

@RestController
@RequestMapping("/api")
public class GradeApiController {
    
    @Autowired
    private GradeService gradeService;
    
    @Autowired
    private StudentService studentService;
    
    @Autowired
    private TeacherService teacherService;
    
    @GetMapping("/student/grades")
    public Result<List<Map<String, Object>>> getStudentGrades(Principal principal) {
        if (principal == null) {
            return Result.error("未登录");
        }
        
        Student student = studentService.findByUsername(principal.getName()).orElse(null);
        if (student == null) {
            return Result.error("学生不存在");
        }
        
        List<Grade> grades = gradeService.findByStudentId(student.getId());
        List<Map<String, Object>> result = grades.stream()
            .map(this::gradeToMap)
            .collect(Collectors.toList());
        
        return Result.success(result);
    }
    
    @GetMapping("/teacher/grades")
    public Result<List<Map<String, Object>>> getTeacherGrades(Principal principal) {
        if (principal == null) {
            return Result.error("未登录");
        }
        
        Teacher teacher = teacherService.findByUsername(principal.getName()).orElse(null);
        if (teacher == null) {
            return Result.error("教师不存在");
        }
        
        List<Grade> grades = gradeService.findByTeacherId(teacher.getId());
        List<Map<String, Object>> result = grades.stream()
            .map(this::gradeToMap)
            .collect(Collectors.toList());
        
        return Result.success(result);
    }
    
    @PostMapping("/teacher/grades")
    public Result<Void> saveGrade(@RequestBody Map<String, Object> params) {
        Long studentId = Long.parseLong(params.get("studentId").toString());
        Long courseId = Long.parseLong(params.get("courseId").toString());
        BigDecimal score = new BigDecimal(params.get("score").toString());
        
        try {
            gradeService.saveGrade(studentId, courseId, score);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    private Map<String, Object> gradeToMap(Grade grade) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", grade.getId());
        map.put("score", grade.getScore());
        map.put("gpa", grade.getGpa());
        
        if (grade.getCourse() != null) {
            Map<String, Object> courseMap = new HashMap<>();
            courseMap.put("id", grade.getCourse().getId());
            courseMap.put("name", grade.getCourse().getName());
            courseMap.put("credit", grade.getCourse().getCredit());
            map.put("course", courseMap);
        }
        
        if (grade.getStudent() != null) {
            Map<String, Object> studentMap = new HashMap<>();
            studentMap.put("id", grade.getStudent().getId());
            studentMap.put("name", grade.getStudent().getRealName());
            studentMap.put("studentNo", grade.getStudent().getStudentNo());
            map.put("student", studentMap);
        }
        
        return map;
    }
}
