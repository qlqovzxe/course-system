package com.coursesystem.controller.api;

import com.coursesystem.common.Result;
import com.coursesystem.entity.*;
import com.coursesystem.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
public class AdminApiController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private StudentService studentService;
    
    @Autowired
    private TeacherService teacherService;
    
    @Autowired
    private CourseService courseService;
    
    @Autowired
    private CourseCategoryService categoryService;
    
    @Autowired
    private ClassroomService classroomService;
    
    @Autowired
    private CourseSelectionService selectionService;
    
    @Autowired
    private GradeService gradeService;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @GetMapping("/users")
    public Result<List<Map<String, Object>>> getUsers(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String role) {
        
        List<User> users = userService.findAll();
        
        if (keyword != null && !keyword.isEmpty()) {
            users = users.stream()
                .filter(u -> u.getUsername().contains(keyword) || u.getRealName().contains(keyword))
                .collect(Collectors.toList());
        }
        
        if (role != null && !role.isEmpty()) {
            users = users.stream()
                .filter(u -> role.equals(u.getRole()))
                .collect(Collectors.toList());
        }
        
        List<Map<String, Object>> result = users.stream()
            .map(this::userToMap)
            .collect(Collectors.toList());
        
        return Result.success(result);
    }
    
    @PostMapping("/users")
    public Result<Void> addUser(@RequestBody Map<String, Object> params) {
        String username = (String) params.get("username");
        if (userService.existsByUsername(username)) {
            return Result.error("用户名已存在");
        }
        
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode((String) params.get("password")));
        user.setRealName((String) params.get("realName"));
        user.setRole((String) params.get("role"));
        user.setPhone((String) params.get("phone"));
        user.setEmail((String) params.get("email"));
        user.setStatus(1);
        
        userService.save(user);
        return Result.success();
    }
    
    @PutMapping("/users/{id}")
    public Result<Void> updateUser(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        User user = userService.findById(id).orElse(null);
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        user.setRealName((String) params.get("realName"));
        user.setRole((String) params.get("role"));
        user.setPhone((String) params.get("phone"));
        user.setEmail((String) params.get("email"));
        
        userService.save(user);
        return Result.success();
    }
    
    @DeleteMapping("/users/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        userService.deleteById(id);
        return Result.success();
    }
    
    @PostMapping("/users/{id}/reset-password")
    public Result<Void> resetPassword(@PathVariable Long id) {
        User user = userService.findById(id).orElse(null);
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        user.setPassword(passwordEncoder.encode("123456"));
        userService.save(user);
        return Result.success();
    }
    
    @GetMapping("/students")
    public Result<Map<String, Object>> getStudents(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String className,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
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
        String studentNo = (String) params.get("studentNo");
        if (studentService.existsByStudentNo(studentNo)) {
            return Result.error("学号已存在");
        }
        
        Student student = new Student();
        student.setStudentNo(studentNo);
        student.setUsername(studentNo);
        student.setPassword(passwordEncoder.encode("123456"));
        student.setRealName((String) params.get("realName"));
        student.setGender((String) params.get("gender"));
        student.setClassName((String) params.get("className"));
        student.setMajor((String) params.get("major"));
        student.setDepartment((String) params.get("department"));
        student.setPhone((String) params.get("phone"));
        student.setEmail((String) params.get("email"));
        student.setRole("student");
        student.setStatus(1);
        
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
        student.setDepartment((String) params.get("department"));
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
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String department,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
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
        String teacherNo = (String) params.get("teacherNo");
        if (teacherService.existsByTeacherNo(teacherNo)) {
            return Result.error("工号已存在");
        }
        
        Teacher teacher = new Teacher();
        teacher.setTeacherNo(teacherNo);
        teacher.setUsername(teacherNo);
        teacher.setPassword(passwordEncoder.encode("123456"));
        teacher.setRealName((String) params.get("realName"));
        teacher.setGender((String) params.get("gender"));
        teacher.setTitle((String) params.get("title"));
        teacher.setDepartment((String) params.get("department"));
        teacher.setPhone((String) params.get("phone"));
        teacher.setEmail((String) params.get("email"));
        teacher.setRole("teacher");
        teacher.setStatus(1);
        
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
    
    @GetMapping("/selections")
    public Result<List<Map<String, Object>>> getSelections(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status) {
        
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
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long courseId) {
        
        List<Grade> grades;
        if (courseId != null) {
            grades = gradeService.findByCourseId(courseId);
        } else {
            grades = gradeService.findAll();
        }
        
        List<Map<String, Object>> result = grades.stream()
            .map(this::gradeToMap)
            .collect(Collectors.toList());
        
        return Result.success(result);
    }
    
    @PostMapping("/categories")
    public Result<Void> addCategory(@RequestBody Map<String, Object> params) {
        CourseCategory category = new CourseCategory();
        category.setName((String) params.get("name"));
        category.setDescription((String) params.get("description"));
        category.setSort(params.get("sort") != null ? Integer.parseInt(params.get("sort").toString()) : 0);
        
        categoryService.save(category);
        return Result.success();
    }
    
    @PutMapping("/categories/{id}")
    public Result<Void> updateCategory(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        CourseCategory category = categoryService.findById(id).orElse(null);
        if (category == null) {
            return Result.error("分类不存在");
        }
        
        category.setName((String) params.get("name"));
        category.setDescription((String) params.get("description"));
        category.setSort(params.get("sort") != null ? Integer.parseInt(params.get("sort").toString()) : 0);
        
        categoryService.save(category);
        return Result.success();
    }
    
    @DeleteMapping("/categories/{id}")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        categoryService.deleteById(id);
        return Result.success();
    }
    
    @PostMapping("/classrooms")
    public Result<Void> addClassroom(@RequestBody Map<String, Object> params) {
        Classroom classroom = new Classroom();
        classroom.setRoomNo((String) params.get("roomNo"));
        classroom.setBuilding((String) params.get("building"));
        classroom.setCapacity(Integer.parseInt(params.get("capacity").toString()));
        classroom.setRoomType((String) params.get("type"));
        classroom.setFacilities((String) params.get("equipment"));
        classroom.setStatus(params.get("status") != null ? Integer.parseInt(params.get("status").toString()) : 1);
        
        classroomService.save(classroom);
        return Result.success();
    }
    
    @PutMapping("/classrooms/{id}")
    public Result<Void> updateClassroom(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        Classroom classroom = classroomService.findById(id).orElse(null);
        if (classroom == null) {
            return Result.error("教室不存在");
        }
        
        classroom.setRoomNo((String) params.get("roomNo"));
        classroom.setBuilding((String) params.get("building"));
        classroom.setCapacity(Integer.parseInt(params.get("capacity").toString()));
        classroom.setRoomType((String) params.get("type"));
        classroom.setFacilities((String) params.get("equipment"));
        classroom.setStatus(Integer.parseInt(params.get("status").toString()));
        
        classroomService.save(classroom);
        return Result.success();
    }
    
    @DeleteMapping("/classrooms/{id}")
    public Result<Void> deleteClassroom(@PathVariable Long id) {
        classroomService.deleteById(id);
        return Result.success();
    }
    
    private Map<String, Object> userToMap(User user) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", user.getId());
        map.put("username", user.getUsername());
        map.put("realName", user.getRealName());
        map.put("role", user.getRole());
        map.put("phone", user.getPhone());
        map.put("email", user.getEmail());
        map.put("status", user.getStatus());
        return map;
    }
    
    private Map<String, Object> studentToMap(Student student) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", student.getId());
        map.put("studentNo", student.getStudentNo());
        map.put("realName", student.getRealName());
        map.put("gender", student.getGender());
        map.put("className", student.getClassName());
        map.put("major", student.getMajor());
        map.put("department", student.getDepartment());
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
            map.put("student", studentMap);
        }
        
        return map;
    }
}
