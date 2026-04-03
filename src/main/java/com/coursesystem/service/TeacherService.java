package com.coursesystem.service;

import com.coursesystem.entity.Teacher;
import com.coursesystem.repository.TeacherRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class TeacherService {
    @Autowired
    private TeacherRepository teacherRepository;
    
    public List<Teacher> findAll() {
        return teacherRepository.findAll();
    }
    
    public Page<Teacher> findAll(Pageable pageable) {
        return teacherRepository.findAll(pageable);
    }
    
    public Optional<Teacher> findById(Long id) {
        return teacherRepository.findById(id);
    }
    
    public Optional<Teacher> findByTeacherNo(String teacherNo) {
        return teacherRepository.findByTeacherNo(teacherNo);
    }
    
    public Optional<Teacher> findByUsername(String username) {
        return teacherRepository.findByUsername(username);
    }
    
    public Teacher save(Teacher teacher) {
        return teacherRepository.save(teacher);
    }
    
    public void deleteById(Long id) {
        teacherRepository.deleteById(id);
    }
    
    public boolean existsByTeacherNo(String teacherNo) {
        return teacherRepository.existsByTeacherNo(teacherNo);
    }
    
    public List<Teacher> findByDepartment(String department) {
        return teacherRepository.findByDepartment(department);
    }
    
    public List<Teacher> findByTitle(String title) {
        return teacherRepository.findByTitle(title);
    }
    
    public Page<Teacher> search(String keyword, Pageable pageable) {
        return teacherRepository.findByRealNameContainingOrTeacherNoContaining(keyword, keyword, pageable);
    }
}
