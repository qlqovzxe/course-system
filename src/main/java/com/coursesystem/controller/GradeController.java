package com.coursesystem.controller;

import com.coursesystem.common.Result;
import com.coursesystem.entity.Grade;
import com.coursesystem.entity.User;
import com.coursesystem.service.GradeService;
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
@RequestMapping("/grade")
public class GradeController {
    
    @Autowired
    private GradeService gradeService;
    
    @Autowired
    private UserService userService;
    
    @GetMapping("/list")
    public String list(@RequestParam(defaultValue = "0") int page,
                      @RequestParam(defaultValue = "10") int size,
                      @RequestParam(required = false) String semester,
                      Model model) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Grade> gradePage;
        
        if (semester != null && !semester.isEmpty()) {
            gradePage = gradeService.findAll(pageable);
            model.addAttribute("grades", gradeService.findBySemester(semester));
        } else {
            gradePage = gradeService.findAll(pageable);
            model.addAttribute("grades", gradePage.getContent());
        }
        
        model.addAttribute("gradePage", gradePage);
        model.addAttribute("semester", semester);
        return "grade/list";
    }
    
    @GetMapping("/my")
    public String myGrades(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername()).orElse(null);
        if (user != null) {
            List<Grade> grades = gradeService.findByStudentId(user.getId());
            Double avgScore = gradeService.calculateAvgScoreByStudent(user.getId());
            model.addAttribute("grades", grades);
            model.addAttribute("avgScore", avgScore);
        }
        return "grade/my";
    }
    
    @GetMapping("/input")
    public String inputForm(@RequestParam(required = false) Long studentId,
                           @RequestParam(required = false) Long courseId,
                           Model model) {
        model.addAttribute("studentId", studentId);
        model.addAttribute("courseId", courseId);
        return "grade/input";
    }
    
    @PostMapping("/save")
    @ResponseBody
    public Result<Grade> save(@RequestBody Grade grade) {
        Grade saved = gradeService.save(grade);
        return Result.success(saved);
    }
    
    @PostMapping("/update")
    @ResponseBody
    public Result<Grade> update(@RequestBody Grade grade) {
        Grade saved = gradeService.save(grade);
        return Result.success(saved);
    }
    
    @PostMapping("/delete/{id}")
    @ResponseBody
    public Result<Void> delete(@PathVariable Long id) {
        gradeService.deleteById(id);
        return Result.success();
    }
    
    @GetMapping("/student/{studentId}")
    @ResponseBody
    public Result<List<Grade>> getByStudent(@PathVariable Long studentId) {
        List<Grade> grades = gradeService.findByStudentId(studentId);
        return Result.success(grades);
    }
    
    @GetMapping("/course/{courseId}")
    @ResponseBody
    public Result<List<Grade>> getByCourse(@PathVariable Long courseId) {
        List<Grade> grades = gradeService.findByCourseId(courseId);
        return Result.success(grades);
    }
}
