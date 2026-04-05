package com.coursesystem.controller.api;

import com.coursesystem.common.Result;
import com.coursesystem.entity.*;
import com.coursesystem.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/student")
public class StudentApiController {
    
    @Autowired
    private StudentService studentService;
    
    @Autowired
    private CourseService courseService;
    
    @Autowired
    private CourseSelectionService selectionService;
    
    @Autowired
    private GradeService gradeService;
    
    @Autowired
    private CourseEvaluationService evaluationService;
    
    @GetMapping("/selections")
    public Result<List<Map<String, Object>>> getSelections(Principal principal) {
        if (principal == null) {
            return Result.error("未登录");
        }
        
        Student student = studentService.findByUsername(principal.getName()).orElse(null);
        if (student == null) {
            return Result.error("学生不存在");
        }
        
        List<CourseSelection> selections = selectionService.findByStudentId(student.getId());
        List<Map<String, Object>> result = selections.stream()
            .map(this::selectionToMap)
            .collect(Collectors.toList());
        
        return Result.success(result);
    }
    
    @PostMapping("/select/{courseId}")
    public Result<Void> selectCourse(@PathVariable Long courseId, Principal principal) {
        if (principal == null) {
            return Result.error("未登录");
        }
        
        Student student = studentService.findByUsername(principal.getName()).orElse(null);
        if (student == null) {
            return Result.error("学生不存在");
        }
        
        boolean success = selectionService.selectCourse(student.getId(), courseId);
        if (success) {
            return Result.success();
        } else {
            return Result.error("选课失败，可能已选该课程或课程已满");
        }
    }
    
    @DeleteMapping("/select/{selectionId}")
    public Result<Void> cancelSelection(@PathVariable Long selectionId, Principal principal) {
        selectionService.cancelSelection(selectionId);
        return Result.success();
    }
    
    @GetMapping("/grades")
    public Result<List<Map<String, Object>>> getGrades(Principal principal) {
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
    
    @GetMapping("/evaluations")
    public Result<List<Map<String, Object>>> getEvaluations(Principal principal) {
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
    
    @PostMapping("/evaluations")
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
        
        evaluationService.createEvaluation(courseId, student.getId(), courseRating, teacherRating, content);
        return Result.success();
    }
    
    @DeleteMapping("/evaluations/{id}")
    public Result<Void> deleteEvaluation(@PathVariable Long id) {
        evaluationService.deleteById(id);
        return Result.success();
    }
    
    @PutMapping("/profile")
    public Result<Void> updateProfile(@RequestBody Map<String, Object> params, Principal principal) {
        if (principal == null) {
            return Result.error("未登录");
        }
        
        Student student = studentService.findByUsername(principal.getName()).orElse(null);
        if (student == null) {
            return Result.error("学生不存在");
        }
        
        student.setGender((String) params.get("gender"));
        student.setClassName((String) params.get("className"));
        student.setMajor((String) params.get("major"));
        student.setDepartment((String) params.get("department"));
        student.setPhone((String) params.get("phone"));
        student.setEmail((String) params.get("email"));
        
        studentService.save(student);
        return Result.success();
    }
    
    private Map<String, Object> selectionToMap(CourseSelection selection) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", selection.getId());
        map.put("status", selection.getStatus());
        map.put("selectTime", selection.getSelectTime());
        map.put("cancelTime", selection.getCancelTime());
        
        if (selection.getCourse() != null) {
            Map<String, Object> courseMap = new HashMap<>();
            courseMap.put("id", selection.getCourse().getId());
            courseMap.put("name", selection.getCourse().getName());
            courseMap.put("credit", selection.getCourse().getCredit());
            courseMap.put("courseNo", selection.getCourse().getCourseNo());
            if (selection.getCourse().getTeacher() != null) {
                courseMap.put("teacherName", selection.getCourse().getTeacher().getRealName());
            }
            if (selection.getCourse().getClassroom() != null) {
                Map<String, Object> classroom = new HashMap<>();
                classroom.put("id", selection.getCourse().getClassroom().getId());
                classroom.put("name", selection.getCourse().getClassroom().getRoomNo());
                courseMap.put("classroom", classroom);
            }
            map.put("course", courseMap);
        }
        
        return map;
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
            courseMap.put("courseNo", grade.getCourse().getCourseNo());
            map.put("course", courseMap);
        }
        
        return map;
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
        
        return map;
    }
}
