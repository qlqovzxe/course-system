package com.coursesystem.controller;

import com.coursesystem.common.Result;
import com.coursesystem.config.CustomUserDetails;
import com.coursesystem.entity.CourseEvaluation;
import com.coursesystem.entity.CourseSelection;
import com.coursesystem.service.CourseEvaluationService;
import com.coursesystem.service.CourseSelectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/evaluation")
public class CourseEvaluationController {
    
    @Autowired
    private CourseEvaluationService evaluationService;
    
    @Autowired
    private CourseSelectionService selectionService;
    
    @GetMapping("/my")
    public String myEvaluations(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        List<CourseEvaluation> evaluations = evaluationService.findByStudentId(userDetails.getId());
        model.addAttribute("evaluations", evaluations);
        return "evaluation/my";
    }
    
    @GetMapping("/create/{courseId}")
    public String createForm(@PathVariable Long courseId, 
                            @AuthenticationPrincipal CustomUserDetails userDetails,
                            Model model) {
        CourseSelection selection = selectionService.findByStudentIdAndCourseId(userDetails.getId(), courseId).orElse(null);
        if (selection == null) {
            return "redirect:/selection/my";
        }
        
        if (evaluationService.existsByCourseIdAndStudentId(courseId, userDetails.getId())) {
            return "redirect:/evaluation/my";
        }
        
        model.addAttribute("selection", selection);
        return "evaluation/create";
    }
    
    @PostMapping("/create")
    @ResponseBody
    public Result<Map<String, Object>> create(
            @RequestParam Long courseId,
            @RequestParam Integer courseRating,
            @RequestParam(required = false) Integer teacherRating,
            @RequestParam(required = false) String content,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        if (evaluationService.existsByCourseIdAndStudentId(courseId, userDetails.getId())) {
            return Result.error("您已经评价过该课程");
        }
        
        CourseEvaluation evaluation = evaluationService.createEvaluation(
            courseId, userDetails.getId(), courseRating, teacherRating, content
        );
        
        if (evaluation == null) {
            return Result.error("评价失败");
        }
        
        Map<String, Object> data = new HashMap<>();
        data.put("id", evaluation.getId());
        return Result.success(data);
    }
    
    @GetMapping("/course/{courseId}")
    public String courseEvaluations(@PathVariable Long courseId, Model model) {
        List<CourseEvaluation> evaluations = evaluationService.findByCourseId(courseId);
        Double avgRating = evaluationService.getAverageCourseRating(courseId);
        model.addAttribute("evaluations", evaluations);
        model.addAttribute("avgRating", avgRating);
        return "evaluation/list";
    }
    
    @PostMapping("/delete/{id}")
    @ResponseBody
    public Result<Void> delete(@PathVariable Long id,
                               @AuthenticationPrincipal CustomUserDetails userDetails) {
        CourseEvaluation evaluation = evaluationService.findById(id).orElse(null);
        if (evaluation == null) {
            return Result.error("评价不存在");
        }
        
        if (!evaluation.getStudent().getId().equals(userDetails.getId())) {
            return Result.error("无权删除");
        }
        
        evaluationService.deleteById(id);
        return Result.success();
    }
}
