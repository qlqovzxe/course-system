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
import java.math.BigDecimal;

@RestController
@RequestMapping("/api/teacher")
public class TeacherApiController {
    
    @Autowired
    private TeacherService teacherService;
    
    @Autowired
    private CourseService courseService;
    
    @Autowired
    private CourseSelectionService selectionService;
    
    @Autowired
    private GradeService gradeService;
    
    @Autowired
    private StudentService studentService;
    
    @GetMapping("/courses")
    public Result<List<Map<String, Object>>> getTeacherCourses(Principal principal) {
        if (principal == null) {
            return Result.error("未登录");
        }
        
        Teacher teacher = teacherService.findByUsername(principal.getName()).orElse(null);
        if (teacher == null) {
            return Result.error("教师不存在");
        }
        
        List<Course> courses = courseService.findByTeacherId(teacher.getId());
        List<Map<String, Object>> result = courses.stream()
            .map(this::courseToMap)
            .collect(Collectors.toList());
        
        return Result.success(result);
    }
    
    @PostMapping("/courses")
    public Result<Void> addCourse(@RequestBody Map<String, Object> params, Principal principal) {
        if (principal == null) {
            return Result.error("未登录");
        }
        
        Teacher teacher = teacherService.findByUsername(principal.getName()).orElse(null);
        if (teacher == null) {
            return Result.error("教师不存在");
        }
        
        Course course = new Course();
        course.setCourseNo((String) params.get("courseNo"));
        course.setName((String) params.get("name"));
        course.setCredit(new BigDecimal(params.get("credit").toString()));
        course.setCourseType((String) params.get("courseType"));
        course.setMaxStudents(Integer.parseInt(params.get("maxStudents").toString()));
        course.setDescription((String) params.get("description"));
        course.setCurrentStudents(0);
        course.setStatus(1);
        course.setTeacher(teacher);
        
        courseService.save(course);
        return Result.success();
    }
    
    @PutMapping("/courses/{id}")
    public Result<Void> updateCourse(@PathVariable Long id, @RequestBody Map<String, Object> params, Principal principal) {
        Course course = courseService.findById(id).orElse(null);
        if (course == null) {
            return Result.error("课程不存在");
        }
        
        course.setName((String) params.get("name"));
        course.setCredit(new BigDecimal(params.get("credit").toString()));
        course.setCourseType((String) params.get("courseType"));
        course.setMaxStudents(Integer.parseInt(params.get("maxStudents").toString()));
        course.setDescription((String) params.get("description"));
        
        courseService.save(course);
        return Result.success();
    }
    
    @GetMapping("/selections")
    public Result<List<Map<String, Object>>> getSelections(
            @RequestParam(required = false) String status,
            Principal principal) {
        
        if (principal == null) {
            return Result.error("未登录");
        }
        
        Teacher teacher = teacherService.findByUsername(principal.getName()).orElse(null);
        if (teacher == null) {
            return Result.error("教师不存在");
        }
        
        List<CourseSelection> selections;
        if (status != null && !status.isEmpty()) {
            selections = selectionService.findByStatus(status);
        } else {
            selections = selectionService.findAll();
        }
        
        List<Course> teacherCourses = courseService.findByTeacherId(teacher.getId());
        List<Long> courseIds = teacherCourses.stream().map(Course::getId).collect(Collectors.toList());
        
        selections = selections.stream()
            .filter(s -> s.getCourse() != null && courseIds.contains(s.getCourse().getId()))
            .collect(Collectors.toList());
        
        List<Map<String, Object>> result = selections.stream()
            .map(this::selectionToMap)
            .collect(Collectors.toList());
        
        return Result.success(result);
    }
    
    @PostMapping("/approve/{id}")
    public Result<Void> approveSelection(@PathVariable Long id) {
        selectionService.approveSelection(id);
        return Result.success();
    }
    
    @PostMapping("/reject/{id}")
    public Result<Void> rejectSelection(@PathVariable Long id) {
        selectionService.rejectSelection(id);
        return Result.success();
    }
    
    @GetMapping("/grades")
    public Result<List<Map<String, Object>>> getGrades(
            @RequestParam(required = false) Long courseId,
            Principal principal) {
        
        if (principal == null) {
            return Result.error("未登录");
        }
        
        Teacher teacher = teacherService.findByUsername(principal.getName()).orElse(null);
        if (teacher == null) {
            return Result.error("教师不存在");
        }
        
        List<Grade> grades;
        if (courseId != null) {
            grades = gradeService.findByCourseId(courseId);
        } else {
            grades = gradeService.findByTeacherId(teacher.getId());
        }
        
        List<Map<String, Object>> result = grades.stream()
            .map(this::gradeToMap)
            .collect(Collectors.toList());
        
        return Result.success(result);
    }
    
    @PostMapping("/grades")
    public Result<Void> saveGrade(@RequestBody Map<String, Object> params, Principal principal) {
        Long studentId = Long.parseLong(params.get("studentId").toString());
        Long courseId = Long.parseLong(params.get("courseId").toString());
        BigDecimal score = new BigDecimal(params.get("score").toString());
        
        gradeService.saveGrade(studentId, courseId, score);
        return Result.success();
    }
    
    @PutMapping("/profile")
    public Result<Void> updateProfile(@RequestBody Map<String, Object> params, Principal principal) {
        if (principal == null) {
            return Result.error("未登录");
        }
        
        Teacher teacher = teacherService.findByUsername(principal.getName()).orElse(null);
        if (teacher == null) {
            return Result.error("教师不存在");
        }
        
        teacher.setGender((String) params.get("gender"));
        teacher.setTitle((String) params.get("title"));
        teacher.setDepartment((String) params.get("department"));
        teacher.setPhone((String) params.get("phone"));
        teacher.setEmail((String) params.get("email"));
        
        teacherService.save(teacher);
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
        map.put("status", course.getStatus());
        
        if (course.getClassroom() != null) {
            Map<String, Object> classroom = new HashMap<>();
            classroom.put("id", course.getClassroom().getId());
            classroom.put("name", course.getClassroom().getRoomNo());
            map.put("classroom", classroom);
        }
        
        return map;
    }
    
    private Map<String, Object> selectionToMap(CourseSelection selection) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", selection.getId());
        map.put("status", selection.getStatus());
        map.put("selectTime", selection.getSelectTime());
        
        if (selection.getCourse() != null) {
            Map<String, Object> courseMap = new HashMap<>();
            courseMap.put("id", selection.getCourse().getId());
            courseMap.put("name", selection.getCourse().getName());
            courseMap.put("credit", selection.getCourse().getCredit());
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
            studentMap.put("className", grade.getStudent().getClassName());
            map.put("student", studentMap);
        }
        
        return map;
    }
}
