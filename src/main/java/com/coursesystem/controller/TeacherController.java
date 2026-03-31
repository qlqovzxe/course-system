package com.coursesystem.controller;

import com.coursesystem.common.Result;
import com.coursesystem.entity.Teacher;
import com.coursesystem.entity.User;
import com.coursesystem.service.TeacherService;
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
@RequestMapping("/teacher")
public class TeacherController {
    
    @Autowired
    private TeacherService teacherService;
    
    @Autowired
    private UserService userService;
    
    @GetMapping("/list")
    public String list(@RequestParam(defaultValue = "0") int page,
                      @RequestParam(defaultValue = "10") int size,
                      @RequestParam(required = false) String department,
                      Model model) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Teacher> teacherPage;
        
        if (department != null && !department.isEmpty()) {
            teacherPage = teacherService.findAll(pageable);
            model.addAttribute("teachers", teacherService.findByDepartment(department));
        } else {
            teacherPage = teacherService.findAll(pageable);
            model.addAttribute("teachers", teacherPage.getContent());
        }
        
        model.addAttribute("teacherPage", teacherPage);
        model.addAttribute("department", department);
        return "teacher/list";
    }
    
    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername()).orElse(null);
        if (user != null) {
            Teacher teacher = teacherService.findById(user.getId()).orElse(null);
            model.addAttribute("teacher", teacher);
        }
        return "teacher/profile";
    }
    
    @GetMapping("/detail/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Teacher teacher = teacherService.findById(id).orElse(null);
        model.addAttribute("teacher", teacher);
        return "teacher/detail";
    }
    
    @PostMapping("/add")
    @ResponseBody
    public Result<Teacher> add(@RequestBody Teacher teacher) {
        if (userService.existsByUsername(teacher.getUsername())) {
            return Result.error("用户名已存在");
        }
        if (teacherService.existsByTeacherNo(teacher.getTeacherNo())) {
            return Result.error("工号已存在");
        }
        Teacher saved = teacherService.save(teacher);
        return Result.success(saved);
    }
    
    @PostMapping("/update")
    @ResponseBody
    public Result<Teacher> update(@RequestBody Teacher teacher) {
        Teacher saved = teacherService.save(teacher);
        return Result.success(saved);
    }
    
    @PostMapping("/delete/{id}")
    @ResponseBody
    public Result<Void> delete(@PathVariable Long id) {
        teacherService.deleteById(id);
        return Result.success();
    }
    
    @GetMapping("/department/{department}")
    @ResponseBody
    public Result<List<Teacher>> getByDepartment(@PathVariable String department) {
        List<Teacher> teachers = teacherService.findByDepartment(department);
        return Result.success(teachers);
    }
}
