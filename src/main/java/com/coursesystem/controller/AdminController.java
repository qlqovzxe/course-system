package com.coursesystem.controller;

import com.coursesystem.common.Result;
import com.coursesystem.entity.Admin;
import com.coursesystem.entity.CourseCategory;
import com.coursesystem.entity.Schedule;
import com.coursesystem.service.AdminService;
import com.coursesystem.service.CourseCategoryService;
import com.coursesystem.service.ScheduleService;
import com.coursesystem.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {
    
    @Autowired
    private AdminService adminService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private CourseCategoryService categoryService;
    
    @Autowired
    private ScheduleService scheduleService;
    
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        return "admin/dashboard";
    }
    
    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        com.coursesystem.entity.User user = userService.findByUsername(userDetails.getUsername()).orElse(null);
        if (user != null) {
            Admin admin = adminService.findById(user.getId()).orElse(null);
            model.addAttribute("admin", admin);
        }
        return "admin/profile";
    }
    
    @GetMapping("/category/list")
    public String categoryList(Model model) {
        List<CourseCategory> categories = categoryService.findAll();
        model.addAttribute("categories", categories);
        return "admin/category/list";
    }
    
    @PostMapping("/category/add")
    @ResponseBody
    public Result<CourseCategory> addCategory(@RequestBody CourseCategory category) {
        if (categoryService.existsByName(category.getName())) {
            return Result.error("分类名称已存在");
        }
        CourseCategory saved = categoryService.save(category);
        return Result.success(saved);
    }
    
    @PostMapping("/category/update")
    @ResponseBody
    public Result<CourseCategory> updateCategory(@RequestBody CourseCategory category) {
        CourseCategory saved = categoryService.save(category);
        return Result.success(saved);
    }
    
    @PostMapping("/category/delete/{id}")
    @ResponseBody
    public Result<Void> deleteCategory(@PathVariable Long id) {
        categoryService.deleteById(id);
        return Result.success();
    }
    
    @GetMapping("/schedule/list")
    public String scheduleList(@RequestParam(required = false) String semester, Model model) {
        List<Schedule> schedules;
        if (semester != null && !semester.isEmpty()) {
            schedules = scheduleService.findBySemester(semester);
        } else {
            schedules = scheduleService.findAll();
        }
        model.addAttribute("schedules", schedules);
        model.addAttribute("semester", semester);
        return "admin/schedule/list";
    }
    
    @PostMapping("/schedule/add")
    @ResponseBody
    public Result<Schedule> addSchedule(@RequestBody Schedule schedule) {
        Schedule saved = scheduleService.save(schedule);
        return Result.success(saved);
    }
    
    @PostMapping("/schedule/update")
    @ResponseBody
    public Result<Schedule> updateSchedule(@RequestBody Schedule schedule) {
        Schedule saved = scheduleService.save(schedule);
        return Result.success(saved);
    }
    
    @PostMapping("/schedule/delete/{id}")
    @ResponseBody
    public Result<Void> deleteSchedule(@PathVariable Long id) {
        scheduleService.deleteById(id);
        return Result.success();
    }
}
