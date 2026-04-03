package com.coursesystem.service;

import com.coursesystem.entity.Student;
import com.coursesystem.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class StudentService {
    @Autowired
    private StudentRepository studentRepository;
    
    public List<Student> findAll() {
        return studentRepository.findAll();
    }
    
    public Page<Student> findAll(Pageable pageable) {
        return studentRepository.findAll(pageable);
    }
    
    public Optional<Student> findById(Long id) {
        return studentRepository.findById(id);
    }
    
    public Optional<Student> findByStudentNo(String studentNo) {
        return studentRepository.findByStudentNo(studentNo);
    }
    
    public Optional<Student> findByUsername(String username) {
        return studentRepository.findByUsername(username);
    }
    
    public Student save(Student student) {
        return studentRepository.save(student);
    }
    
    public void deleteById(Long id) {
        studentRepository.deleteById(id);
    }
    
    public boolean existsByStudentNo(String studentNo) {
        return studentRepository.existsByStudentNo(studentNo);
    }
    
    public List<Student> findByClassName(String className) {
        return studentRepository.findByClassName(className);
    }
    
    public List<Student> findByMajor(String major) {
        return studentRepository.findByMajor(major);
    }
    
    public List<Student> findByDepartment(String department) {
        return studentRepository.findByDepartment(department);
    }
    
    public Page<Student> search(String keyword, Pageable pageable) {
        return studentRepository.findByRealNameContainingOrStudentNoContaining(keyword, keyword, pageable);
    }
}
