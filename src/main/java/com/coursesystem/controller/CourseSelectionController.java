package com.coursesystem.controller;

import com.coursesystem.common.Result;
import com.coursesystem.entity.CourseSelection;
import com.coursesystem.entity.Student;
import com.coursesystem.entity.User;
import com.coursesystem.service.CourseSelectionService;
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
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/selection")
public class CourseSelectionController {
    
    @Autowired
    private CourseSelectionService selectionService;
    
    @Autowired
    private StudentService studentService;
    
    @Autowired
    private UserService userService;
    
    @GetMapping("/list")
    public String list(@RequestParam(defaultValue = "0") int page,
                      @RequestParam(defaultValue = "10") int size,
                      @RequestParam(required = false) String status,
                      Model model) {
        Pageable pageable = PageRequest.of(page, size);
        Page<CourseSelection> selectionPage;
        
        if (status != null && !status.isEmpty()) {
            selectionPage = selectionService.findAll(pageable);
            model.addAttribute("selections", selectionService.findByStatus(status));
        } else {
            selectionPage = selectionService.findAll(pageable);
            model.addAttribute("selections", selectionPage.getContent());
        }
        
        List<CourseSelection> allSelections = selectionService.findAll();
        model.addAttribute("selectionPage", selectionPage);
        model.addAttribute("status", status);
        model.addAttribute("pendingCount", allSelections.stream().filter(s -> "pending".equals(s.getStatus())).count());
        model.addAttribute("approvedCount", allSelections.stream().filter(s -> "approved".equals(s.getStatus())).count());
        model.addAttribute("rejectedCount", allSelections.stream().filter(s -> "rejected".equals(s.getStatus())).count());
        return "selection/list";
    }
    
    @GetMapping("/my")
    public String mySelections(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername()).orElse(null);
        List<CourseSelection> selections = new ArrayList<>();
        if (user != null) {
            selections = selectionService.findByStudentId(user.getId());
        }
        model.addAttribute("selections", selections);
        model.addAttribute("approvedCount", selections.stream().filter(s -> "approved".equals(s.getStatus())).count());
        model.addAttribute("pendingCount", selections.stream().filter(s -> "pending".equals(s.getStatus())).count());
        model.addAttribute("cancelledCount", selections.stream().filter(s -> "cancelled".equals(s.getStatus())).count());
        return "selection/my";
    }
    
    @PostMapping("/select")
    @ResponseBody
    public Result<Void> selectCourse(@AuthenticationPrincipal UserDetails userDetails,
                                    @RequestParam Long courseId) {
        User user = userService.findByUsername(userDetails.getUsername()).orElse(null);
        if (user == null) {
            return Result.error("用户未登录");
        }
        
        boolean success = selectionService.selectCourse(user.getId(), courseId);
        if (success) {
            return Result.success();
        } else {
            return Result.error("选课失败，可能已选该课程或课程已满");
        }
    }
    
    @PostMapping("/cancel")
    @ResponseBody
    public Result<Void> cancelCourse(@AuthenticationPrincipal UserDetails userDetails,
                                    @RequestParam Long courseId) {
        User user = userService.findByUsername(userDetails.getUsername()).orElse(null);
        if (user == null) {
            return Result.error("用户未登录");
        }
        
        boolean success = selectionService.cancelCourse(user.getId(), courseId);
        if (success) {
            return Result.success();
        } else {
            return Result.error("取消选课失败");
        }
    }
    
    @PostMapping("/approve/{id}")
    @ResponseBody
    public Result<Void> approve(@PathVariable Long id) {
        boolean success = selectionService.approveSelection(id);
        if (success) {
            return Result.success();
        } else {
            return Result.error("审批失败");
        }
    }
    
    @PostMapping("/reject/{id}")
    @ResponseBody
    public Result<Void> reject(@PathVariable Long id) {
        boolean success = selectionService.rejectSelection(id);
        if (success) {
            return Result.success();
        } else {
            return Result.error("拒绝失败");
        }
    }
    
    @GetMapping("/course/{courseId}")
    @ResponseBody
    public Result<List<CourseSelection>> getByCourse(@PathVariable Long courseId) {
        List<CourseSelection> selections = selectionService.findByCourseId(courseId);
        return Result.success(selections);
    }
}
