package com.coursesystem.controller.api;

import com.coursesystem.common.Result;
import com.coursesystem.entity.CourseEvaluation;
import com.coursesystem.entity.Student;
import com.coursesystem.service.CourseEvaluationService;
import com.coursesystem.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class EvaluationApiController {
    
    @Autowired
    private CourseEvaluationService evaluationService;
    
    @Autowired
    private StudentService studentService;
    
    @GetMapping("/student/evaluations")
    public Result<List<Map<String, Object>>> getStudentEvaluations(Principal principal) {
        if (principal == null) {
            return Result.error("未登录");
        }
        
        Student student = studentService.findByUsername(principal.getName()).orElse(null);
        if (student == null) {
            return Result.error("学生不存在");
        }
        
        List<CourseEvaluation> evaluations = evaluationService.findByStudentId(student.getId());
        List<Map<String, Object>> result = evaluations.stream()
            .map(this::evaluationToMap)
            .collect(Collectors.toList());
        
        return Result.success(result);
    }
    
    @GetMapping("/evaluations/course/{courseId}")
    public Result<List<Map<String, Object>>> getCourseEvaluations(@PathVariable Long courseId) {
        List<CourseEvaluation> evaluations = evaluationService.findByCourseId(courseId);
        List<Map<String, Object>> result = evaluations.stream()
            .map(this::evaluationToMap)
            .collect(Collectors.toList());
        
        return Result.success(result);
    }
    
    @PostMapping("/student/evaluations")
    public Result<Void> createEvaluation(@RequestBody Map<String, Object> params, Principal principal) {
        if (principal == null) {
            return Result.error("未登录");
        }
        
        Student student = studentService.findByUsername(principal.getName()).orElse(null);
        if (student == null) {
            return Result.error("学生不存在");
        }
        
        Long courseId = Long.parseLong(params.get("courseId").toString());
        Integer courseRating = Integer.parseInt(params.get("courseRating").toString());
        Integer teacherRating = params.get("teacherRating") != null ? 
            Integer.parseInt(params.get("teacherRating").toString()) : null;
        String content = (String) params.get("content");
        
        try {
            evaluationService.createEvaluation(courseId, student.getId(), courseRating, teacherRating, content);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @DeleteMapping("/student/evaluations/{id}")
    public Result<Void> deleteEvaluation(@PathVariable Long id) {
        try {
            evaluationService.deleteById(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    private Map<String, Object> evaluationToMap(CourseEvaluation evaluation) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", evaluation.getId());
        map.put("courseRating", evaluation.getCourseRating());
        map.put("teacherRating", evaluation.getTeacherRating());
        map.put("content", evaluation.getContent());
        map.put("createTime", evaluation.getCreateTime());
        
        if (evaluation.getCourse() != null) {
            Map<String, Object> courseMap = new HashMap<>();
            courseMap.put("id", evaluation.getCourse().getId());
            courseMap.put("name", evaluation.getCourse().getName());
            map.put("course", courseMap);
        }
        
        if (evaluation.getStudent() != null) {
            Map<String, Object> studentMap = new HashMap<>();
            studentMap.put("id", evaluation.getStudent().getId());
            studentMap.put("name", evaluation.getStudent().getRealName());
            map.put("student", studentMap);
        }
        
        return map;
    }
}
