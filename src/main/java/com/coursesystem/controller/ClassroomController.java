package com.coursesystem.controller;

import com.coursesystem.common.Result;
import com.coursesystem.entity.Classroom;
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
@RequestMapping("/classroom")
public class ClassroomController {
    
    @Autowired
    private ClassroomService classroomService;
    
    @GetMapping("/list")
    public String list(@RequestParam(defaultValue = "0") int page,
                      @RequestParam(defaultValue = "10") int size,
                      @RequestParam(required = false) String building,
                      Model model) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Classroom> classroomPage;
        
        if (building != null && !building.isEmpty()) {
            classroomPage = classroomService.findAll(pageable);
            model.addAttribute("classrooms", classroomService.findByBuilding(building));
        } else {
            classroomPage = classroomService.findAll(pageable);
            model.addAttribute("classrooms", classroomPage.getContent());
        }
        
        model.addAttribute("classroomPage", classroomPage);
        model.addAttribute("building", building);
        return "classroom/list";
    }
    
    @GetMapping("/detail/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Classroom classroom = classroomService.findById(id).orElse(null);
        model.addAttribute("classroom", classroom);
        return "classroom/detail";
    }
    
    @PostMapping("/add")
    @ResponseBody
    public Result<Classroom> add(@RequestBody Classroom classroom) {
        if (classroomService.existsByRoomNo(classroom.getRoomNo())) {
            return Result.error("教室编号已存在");
        }
        Classroom saved = classroomService.save(classroom);
        return Result.success(saved);
    }
    
    @PostMapping("/update")
    @ResponseBody
    public Result<Classroom> update(@RequestBody Classroom classroom) {
        Classroom saved = classroomService.save(classroom);
        return Result.success(saved);
    }
    
    @PostMapping("/delete/{id}")
    @ResponseBody
    public Result<Void> delete(@PathVariable Long id) {
        classroomService.deleteById(id);
        return Result.success();
    }
    
    @GetMapping("/available")
    @ResponseBody
    public Result<List<Classroom>> getAvailable() {
        List<Classroom> classrooms = classroomService.findByStatus(1);
        return Result.success(classrooms);
    }
}
