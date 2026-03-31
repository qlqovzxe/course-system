package com.coursesystem.controller;

import com.coursesystem.common.Result;
import com.coursesystem.entity.Student;
import com.coursesystem.entity.User;
import com.coursesystem.service.StudentService;
import com.coursesystem.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Controller
@RequestMapping("/student")
public class StudentController {
    
    @Autowired
    private StudentService studentService;
    
    @Autowired
    private UserService userService;
    
    @GetMapping("/list")
    public String list(@RequestParam(defaultValue = "0") int page,
                      @RequestParam(defaultValue = "10") int size,
                      @RequestParam(required = false) String className,
                      Model model) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Student> studentPage;
        
        if (className != null && !className.isEmpty()) {
            studentPage = studentService.findAll(pageable);
            model.addAttribute("students", studentService.findByClassName(className));
        } else {
            studentPage = studentService.findAll(pageable);
            model.addAttribute("students", studentPage.getContent());
        }
        
        model.addAttribute("studentPage", studentPage);
        model.addAttribute("className", className);
        return "student/list";
    }
    
    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername()).orElse(null);
        if (user != null) {
            Student student = studentService.findById(user.getId()).orElse(null);
            model.addAttribute("student", student);
        }
        return "student/profile";
    }
    
    @GetMapping("/detail/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Student student = studentService.findById(id).orElse(null);
        model.addAttribute("student", student);
        return "student/detail";
    }
    
    @PostMapping("/add")
    @ResponseBody
    public Result<Student> add(@RequestBody Student student) {
        if (userService.existsByUsername(student.getUsername())) {
            return Result.error("用户名已存在");
        }
        if (studentService.existsByStudentNo(student.getStudentNo())) {
            return Result.error("学号已存在");
        }
        Student saved = studentService.save(student);
        return Result.success(saved);
    }
    
    @PostMapping("/update")
    @ResponseBody
    public Result<Student> update(@RequestBody Student student) {
        Student saved = studentService.save(student);
        return Result.success(saved);
    }
    
    @PostMapping("/delete/{id}")
    @ResponseBody
    public Result<Void> delete(@PathVariable Long id) {
        studentService.deleteById(id);
        return Result.success();
    }
    
    @GetMapping("/major/{major}")
    @ResponseBody
    public Result<List<Student>> getByMajor(@PathVariable String major) {
        List<Student> students = studentService.findByMajor(major);
        return Result.success(students);
    }
}
