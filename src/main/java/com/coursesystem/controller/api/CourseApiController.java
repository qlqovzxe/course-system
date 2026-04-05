package com.coursesystem.controller.api;

import com.coursesystem.common.Result;
import com.coursesystem.entity.Course;
import com.coursesystem.entity.CourseCategory;
import com.coursesystem.entity.Classroom;
import com.coursesystem.entity.Teacher;
import com.coursesystem.service.CourseService;
import com.coursesystem.service.CourseCategoryService;
import com.coursesystem.service.ClassroomService;
import com.coursesystem.service.TeacherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class CourseApiController {
    
    @Autowired
    private CourseService courseService;
    
    @Autowired
    private CourseCategoryService categoryService;
    
    @Autowired
    private ClassroomService classroomService;
    
    @Autowired
    private TeacherService teacherService;
    
    @GetMapping("/courses")
    public Result<Map<String, Object>> getCourseList(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Principal principal) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Course> coursePage;
        
        if (keyword != null && !keyword.isEmpty()) {
            coursePage = courseService.searchCourses(keyword, pageable);
        } else if (categoryId != null) {
            coursePage = courseService.findByCategoryId(categoryId, pageable);
        } else {
            coursePage = courseService.findAll(pageable);
        }
        
        List<Map<String, Object>> courses = coursePage.getContent().stream()
            .map(this::courseToMap)
            .collect(Collectors.toList());
        
        Map<String, Object> data = new HashMap<>();
        data.put("courses", courses);
        data.put("totalElements", coursePage.getTotalElements());
        data.put("totalPages", coursePage.getTotalPages());
        data.put("currentPage", page);
        
        return Result.success(data);
    }
    
    @GetMapping("/courses/{id}")
    public Result<Map<String, Object>> getCourseDetail(@PathVariable Long id) {
        Course course = courseService.findByIdWithDetails(id).orElse(null);
        if (course == null) {
            return Result.error("课程不存在");
        }
        return Result.success(courseToMap(course));
    }
    
    @GetMapping("/categories")
    public Result<List<Map<String, Object>>> getCategories() {
        List<CourseCategory> categories = categoryService.findAll();
        List<Map<String, Object>> result = categories.stream()
            .map(c -> {
                Map<String, Object> map = new HashMap<>();
                map.put("id", c.getId());
                map.put("name", c.getName());
                map.put("description", c.getDescription());
                map.put("sort", c.getSort());
                return map;
            })
            .collect(Collectors.toList());
        return Result.success(result);
    }
    
    @GetMapping("/classrooms")
    public Result<List<Map<String, Object>>> getClassrooms() {
        List<Classroom> classrooms = classroomService.findAll();
        List<Map<String, Object>> result = classrooms.stream()
            .map(c -> {
                Map<String, Object> map = new HashMap<>();
                map.put("id", c.getId());
                map.put("roomNo", c.getRoomNo());
                map.put("name", c.getRoomNo());
                map.put("building", c.getBuilding());
                map.put("capacity", c.getCapacity());
                map.put("type", c.getRoomType());
                map.put("equipment", c.getFacilities());
                map.put("status", c.getStatus());
                return map;
            })
            .collect(Collectors.toList());
        return Result.success(result);
    }
    
    @GetMapping("/teachers")
    public Result<List<Map<String, Object>>> getTeachers() {
        List<Teacher> teachers = teacherService.findAll();
        List<Map<String, Object>> result = teachers.stream()
            .map(t -> {
                Map<String, Object> map = new HashMap<>();
                map.put("id", t.getId());
                map.put("name", t.getRealName());
                map.put("teacherNo", t.getTeacherNo());
                return map;
            })
            .collect(Collectors.toList());
        return Result.success(result);
    }
    
    @PostMapping("/admin/courses")
    public Result<Void> addCourse(@RequestBody Map<String, Object> params) {
        Course course = new Course();
        course.setCourseNo((String) params.get("courseNo"));
        course.setName((String) params.get("name"));
        course.setCredit(new java.math.BigDecimal(params.get("credit").toString()));
        course.setCourseType((String) params.get("courseType"));
        course.setMaxStudents(Integer.parseInt(params.get("maxStudents").toString()));
        course.setDescription((String) params.get("description"));
        course.setCurrentStudents(0);
        course.setStatus(1);
        
        if (params.get("teacherId") != null && !params.get("teacherId").toString().isEmpty()) {
            Teacher teacher = teacherService.findById(Long.parseLong(params.get("teacherId").toString())).orElse(null);
            course.setTeacher(teacher);
        }
        if (params.get("categoryId") != null && !params.get("categoryId").toString().isEmpty()) {
            CourseCategory category = categoryService.findById(Long.parseLong(params.get("categoryId").toString())).orElse(null);
            course.setCategory(category);
        }
        if (params.get("classroomId") != null && !params.get("classroomId").toString().isEmpty()) {
            Classroom classroom = classroomService.findById(Long.parseLong(params.get("classroomId").toString())).orElse(null);
            course.setClassroom(classroom);
        }
        
        courseService.save(course);
        return Result.success();
    }
    
    @PutMapping("/admin/courses/{id}")
    public Result<Void> updateCourse(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        Course course = courseService.findById(id).orElse(null);
        if (course == null) {
            return Result.error("课程不存在");
        }
        
        course.setCourseNo((String) params.get("courseNo"));
        course.setName((String) params.get("name"));
        course.setCredit(new java.math.BigDecimal(params.get("credit").toString()));
        course.setCourseType((String) params.get("courseType"));
        course.setMaxStudents(Integer.parseInt(params.get("maxStudents").toString()));
        course.setDescription((String) params.get("description"));
        
        if (params.get("teacherId") != null && !params.get("teacherId").toString().isEmpty()) {
            Teacher teacher = teacherService.findById(Long.parseLong(params.get("teacherId").toString())).orElse(null);
            course.setTeacher(teacher);
        } else {
            course.setTeacher(null);
        }
        if (params.get("categoryId") != null && !params.get("categoryId").toString().isEmpty()) {
            CourseCategory category = categoryService.findById(Long.parseLong(params.get("categoryId").toString())).orElse(null);
            course.setCategory(category);
        } else {
            course.setCategory(null);
        }
        if (params.get("classroomId") != null && !params.get("classroomId").toString().isEmpty()) {
            Classroom classroom = classroomService.findById(Long.parseLong(params.get("classroomId").toString())).orElse(null);
            course.setClassroom(classroom);
        } else {
            course.setClassroom(null);
        }
        
        courseService.save(course);
        return Result.success();
    }
    
    @DeleteMapping("/admin/courses/{id}")
    public Result<Void> deleteCourse(@PathVariable Long id) {
        courseService.deleteById(id);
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
        
        if (course.getTeacher() != null) {
            Map<String, Object> teacher = new HashMap<>();
            teacher.put("id", course.getTeacher().getId());
            teacher.put("name", course.getTeacher().getRealName());
            teacher.put("teacherNo", course.getTeacher().getTeacherNo());
            map.put("teacher", teacher);
        }
        
        if (course.getCategory() != null) {
            Map<String, Object> category = new HashMap<>();
            category.put("id", course.getCategory().getId());
            category.put("name", course.getCategory().getName());
            map.put("category", category);
        }
        
        if (course.getClassroom() != null) {
            Map<String, Object> classroom = new HashMap<>();
            classroom.put("id", course.getClassroom().getId());
            classroom.put("name", course.getClassroom().getRoomNo());
            classroom.put("roomNo", course.getClassroom().getRoomNo());
            classroom.put("capacity", course.getClassroom().getCapacity());
            map.put("classroom", classroom);
        }
        
        return map;
    }
}
