package com.coursesystem.controller.api;

import com.coursesystem.common.Result;
import com.coursesystem.entity.CourseSelection;
import com.coursesystem.entity.Course;
import com.coursesystem.entity.Student;
import com.coursesystem.service.CourseSelectionService;
import com.coursesystem.service.CourseService;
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
public class SelectionApiController {
    
    @Autowired
    private CourseSelectionService selectionService;
    
    @Autowired
    private CourseService courseService;
    
    @Autowired
    private StudentService studentService;
    
    @GetMapping("/student/selections")
    public Result<List<Map<String, Object>>> getStudentSelections(Principal principal) {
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
    
    @PostMapping("/student/select/{courseId}")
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
    
    @DeleteMapping("/student/select/{selectionId}")
    public Result<Void> cancelSelection(@PathVariable Long selectionId, Principal principal) {
        if (principal == null) {
            return Result.error("未登录");
        }
        
        selectionService.cancelSelection(selectionId);
        return Result.success();
    }
    
    @GetMapping("/teacher/selections")
    public Result<List<Map<String, Object>>> getTeacherSelections(
            @RequestParam(required = false) String status,
            Principal principal) {
        if (principal == null) {
            return Result.error("未登录");
        }
        
        List<CourseSelection> selections;
        if (status != null && !status.isEmpty()) {
            selections = selectionService.findByStatus(status);
        } else {
            selections = selectionService.findAll();
        }
        
        List<Map<String, Object>> result = selections.stream()
            .map(this::selectionToMap)
            .collect(Collectors.toList());
        
        return Result.success(result);
    }
    
    @PostMapping("/teacher/approve/{selectionId}")
    public Result<Void> approveSelection(@PathVariable Long selectionId) {
        boolean success = selectionService.approveSelection(selectionId);
        if (success) {
            return Result.success();
        } else {
            return Result.error("审批失败");
        }
    }
    
    @PostMapping("/teacher/reject/{selectionId}")
    public Result<Void> rejectSelection(@PathVariable Long selectionId) {
        boolean success = selectionService.rejectSelection(selectionId);
        if (success) {
            return Result.success();
        } else {
            return Result.error("拒绝失败");
        }
    }
    
    private Map<String, Object> selectionToMap(CourseSelection selection) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", selection.getId());
        map.put("status", selection.getStatus());
        map.put("selectTime", selection.getSelectTime());
        
        Course course = selection.getCourse();
        if (course != null) {
            Map<String, Object> courseMap = new HashMap<>();
            courseMap.put("id", course.getId());
            courseMap.put("name", course.getName());
            courseMap.put("credit", course.getCredit());
            courseMap.put("courseNo", course.getCourseNo());
            if (course.getTeacher() != null) {
                courseMap.put("teacherName", course.getTeacher().getRealName());
            }
            map.put("course", courseMap);
        }
        
        if (selection.getStudent() != null) {
            Map<String, Object> studentMap = new HashMap<>();
            studentMap.put("id", selection.getStudent().getId());
            studentMap.put("name", selection.getStudent().getRealName());
            studentMap.put("studentNo", selection.getStudent().getStudentNo());
            map.put("student", studentMap);
        }
        
        return map;
    }
}
