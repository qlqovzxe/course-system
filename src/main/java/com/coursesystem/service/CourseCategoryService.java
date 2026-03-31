package com.coursesystem.service;

import com.coursesystem.entity.CourseCategory;
import com.coursesystem.repository.CourseCategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class CourseCategoryService {
    @Autowired
    private CourseCategoryRepository courseCategoryRepository;
    
    public List<CourseCategory> findAll() {
        return courseCategoryRepository.findAllByOrderBySortAsc();
    }
    
    public Optional<CourseCategory> findById(Long id) {
        return courseCategoryRepository.findById(id);
    }
    
    public Optional<CourseCategory> findByName(String name) {
        return courseCategoryRepository.findByName(name);
    }
    
    public CourseCategory save(CourseCategory category) {
        return courseCategoryRepository.save(category);
    }
    
    public void deleteById(Long id) {
        courseCategoryRepository.deleteById(id);
    }
    
    public boolean existsByName(String name) {
        return courseCategoryRepository.existsByName(name);
    }
    
    public List<CourseCategory> findByStatus(Integer status) {
        return courseCategoryRepository.findByStatus(status);
    }
}
