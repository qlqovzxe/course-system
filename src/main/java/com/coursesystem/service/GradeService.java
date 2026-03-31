package com.coursesystem.service;

import com.coursesystem.entity.Grade;
import com.coursesystem.repository.GradeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class GradeService {
    @Autowired
    private GradeRepository gradeRepository;
    
    public List<Grade> findAll() {
        return gradeRepository.findAll();
    }
    
    public Page<Grade> findAll(Pageable pageable) {
        return gradeRepository.findAll(pageable);
    }
    
    public Optional<Grade> findById(Long id) {
        return gradeRepository.findById(id);
    }
    
    public List<Grade> findByStudentId(Long studentId) {
        return gradeRepository.findByStudentId(studentId);
    }
    
    public List<Grade> findByCourseId(Long courseId) {
        return gradeRepository.findByCourseId(courseId);
    }
    
    public List<Grade> findByTeacherId(Long teacherId) {
        return gradeRepository.findByTeacherId(teacherId);
    }
    
    public List<Grade> findBySemester(String semester) {
        return gradeRepository.findBySemester(semester);
    }
    
    public Optional<Grade> findByStudentIdAndCourseId(Long studentId, Long courseId) {
        return gradeRepository.findByStudentIdAndCourseId(studentId, courseId);
    }
    
    public boolean existsByStudentIdAndCourseId(Long studentId, Long courseId) {
        return gradeRepository.existsByStudentIdAndCourseId(studentId, courseId);
    }
    
    public Grade save(Grade grade) {
        calculateTotalScore(grade);
        calculateGradeLevel(grade);
        return gradeRepository.save(grade);
    }
    
    public void deleteById(Long id) {
        gradeRepository.deleteById(id);
    }
    
    public Double calculateAvgScoreByStudent(Long studentId) {
        return gradeRepository.calculateAvgScoreByStudent(studentId);
    }
    
    private void calculateTotalScore(Grade grade) {
        BigDecimal usual = grade.getUsualScore() != null ? grade.getUsualScore() : BigDecimal.ZERO;
        BigDecimal exam = grade.getExamScore() != null ? grade.getExamScore() : BigDecimal.ZERO;
        
        BigDecimal usualWeight = new BigDecimal("0.3");
        BigDecimal examWeight = new BigDecimal("0.7");
        
        BigDecimal total = usual.multiply(usualWeight).add(exam.multiply(examWeight));
        grade.setTotalScore(total.setScale(2, BigDecimal.ROUND_HALF_UP));
    }
    
    private void calculateGradeLevel(Grade grade) {
        BigDecimal total = grade.getTotalScore();
        if (total == null) {
            return;
        }
        
        double score = total.doubleValue();
        String level;
        
        if (score >= 90) {
            level = "优秀";
        } else if (score >= 80) {
            level = "良好";
        } else if (score >= 70) {
            level = "中等";
        } else if (score >= 60) {
            level = "及格";
        } else {
            level = "不及格";
        }
        
        grade.setGradeLevel(level);
    }
}
