package com.coursesystem.service;

import com.coursesystem.entity.Grade;
import com.coursesystem.entity.Course;
import com.coursesystem.entity.Student;
import com.coursesystem.repository.GradeRepository;
import com.coursesystem.repository.CourseRepository;
import com.coursesystem.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

@Service
public class GradeService {
    @Autowired
    private GradeRepository gradeRepository;
    
    @Autowired
    private CourseRepository courseRepository;
    
    @Autowired
    private StudentRepository studentRepository;
    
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
        calculateGpa(grade);
        return gradeRepository.save(grade);
    }
    
    @Transactional
    public Grade saveGrade(Long studentId, Long courseId, BigDecimal score) {
        Student student = studentRepository.findById(studentId).orElse(null);
        Course course = courseRepository.findById(courseId).orElse(null);
        
        if (student == null || course == null) {
            throw new RuntimeException("学生或课程不存在");
        }
        
        Grade grade = gradeRepository.findByStudentIdAndCourseId(studentId, courseId).orElse(null);
        if (grade == null) {
            grade = new Grade();
            grade.setStudent(student);
            grade.setCourse(course);
        }
        
        grade.setScore(score);
        calculateGpa(grade);
        
        return gradeRepository.save(grade);
    }
    
    public void deleteById(Long id) {
        gradeRepository.deleteById(id);
    }
    
    public Double calculateAvgScoreByStudent(Long studentId) {
        return gradeRepository.calculateAvgScoreByStudent(studentId);
    }
    
    private void calculateGpa(Grade grade) {
        BigDecimal score = grade.getScore();
        if (score == null) {
            return;
        }
        
        double s = score.doubleValue();
        double gpa;
        
        if (s >= 90) {
            gpa = 4.0;
        } else if (s >= 85) {
            gpa = 3.7;
        } else if (s >= 80) {
            gpa = 3.3;
        } else if (s >= 75) {
            gpa = 3.0;
        } else if (s >= 70) {
            gpa = 2.7;
        } else if (s >= 65) {
            gpa = 2.3;
        } else if (s >= 60) {
            gpa = 2.0;
        } else {
            gpa = 0;
        }
        
        grade.setGpa(BigDecimal.valueOf(gpa).setScale(1, RoundingMode.HALF_UP));
    }
}
