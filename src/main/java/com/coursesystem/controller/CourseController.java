package com.coursesystem.controller;

import com.coursesystem.common.Result;
import com.coursesystem.entity.Course;
import com.coursesystem.entity.CourseCategory;
import com.coursesystem.service.CourseService;
import com.coursesystem.service.CourseCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Controller
@RequestMapping("/course")
public class CourseController {
    
    @Autowired
    private CourseService courseService;
    
    @Autowired
    private CourseCategoryService categoryService;
    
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
        model.addAttribute("categories", categories);
        model.addAttribute("coursePage", coursePage);
        model.addAttribute("keyword", keyword);
        model.addAttribute("categoryId", categoryId);
        
        return "course/list";
    }
    
    @GetMapping("/available")
    @ResponseBody
    public Result<List<Course>> getAvailableCourses() {
        List<Course> courses = courseService.findAvailableCourses();
        return Result.success(courses);
    }
    
    @GetMapping("/detail/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Course course = courseService.findByIdWithDetails(id).orElse(null);
        model.addAttribute("course", course);
        return "course/detail";
    }
    
    @GetMapping("/detail/json/{id}")
    @ResponseBody
    public Result<Course> getDetailJson(@PathVariable Long id) {
        Course course = courseService.findByIdWithDetails(id).orElse(null);
        if (course == null) {
            return Result.error("课程不存在");
        }
        return Result.success(course);
    }
    
    @PostMapping("/add")
    @ResponseBody
    public Result<Course> add(@RequestBody Course course) {
        if (courseService.existsByCourseNo(course.getCourseNo())) {
            return Result.error("课程编号已存在");
        }
        Course saved = courseService.save(course);
        return Result.success(saved);
    }
    
    @PostMapping("/update")
    @ResponseBody
    public Result<Course> update(@RequestBody Course course) {
        Course saved = courseService.save(course);
        return Result.success(saved);
    }
    
    @PostMapping("/delete/{id}")
    @ResponseBody
    public Result<Void> delete(@PathVariable Long id) {
        courseService.deleteById(id);
        return Result.success();
    }
    
    @GetMapping("/teacher/{teacherId}")
    @ResponseBody
    public Result<List<Course>> getByTeacher(@PathVariable Long teacherId) {
        List<Course> courses = courseService.findByTeacherId(teacherId);
        return Result.success(courses);
    }
}
