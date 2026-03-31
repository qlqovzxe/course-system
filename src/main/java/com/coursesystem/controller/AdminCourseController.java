package com.coursesystem.controller;

import com.coursesystem.entity.Course;
import com.coursesystem.entity.CourseCategory;
import com.coursesystem.entity.Teacher;
import com.coursesystem.entity.Classroom;
import com.coursesystem.service.CourseService;
import com.coursesystem.service.CourseCategoryService;
import com.coursesystem.service.TeacherService;
import com.coursesystem.service.ClassroomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Controller
@RequestMapping("/admin/course")
public class AdminCourseController {
    
    @Autowired
    private CourseService courseService;
    
    @Autowired
    private CourseCategoryService categoryService;
    
    @Autowired
    private TeacherService teacherService;
    
    @Autowired
    private ClassroomService classroomService;
    
    @GetMapping("/list")
    public String list(@RequestParam(defaultValue = "0") int page,
                      @RequestParam(defaultValue = "10") int size,
                      @RequestParam(required = false) String keyword,
                      @RequestParam(required = false) Long categoryId,
                      Model model) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Course> coursePage;
        
        if (keyword != null && !keyword.isEmpty()) {
            coursePage = courseService.findAll(pageable);
            model.addAttribute("courses", courseService.searchByKeyword(keyword));
        } else if (categoryId != null) {
            coursePage = courseService.findAll(pageable);
            model.addAttribute("courses", courseService.findByCategoryId(categoryId));
        } else {
            coursePage = courseService.findAll(pageable);
            model.addAttribute("courses", coursePage.getContent());
        }
        
        List<CourseCategory> categories = categoryService.findAll();
        List<Teacher> teachers = teacherService.findAll();
        List<Classroom> classrooms = classroomService.findAll();
        
        model.addAttribute("categories", categories);
        model.addAttribute("teachers", teachers);
        model.addAttribute("classrooms", classrooms);
        model.addAttribute("coursePage", coursePage);
        model.addAttribute("keyword", keyword);
        model.addAttribute("categoryId", categoryId);
        
        return "admin/course/list";
    }
}
