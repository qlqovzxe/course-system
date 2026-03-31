package com.coursesystem.service;

import com.coursesystem.entity.CourseEvaluation;
import com.coursesystem.entity.Course;
import com.coursesystem.entity.Student;
import com.coursesystem.entity.Teacher;
import com.coursesystem.repository.CourseEvaluationRepository;
import com.coursesystem.repository.CourseRepository;
import com.coursesystem.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
public class CourseEvaluationService {
    @Autowired
    private CourseEvaluationRepository evaluationRepository;
    
    @Autowired
    private CourseRepository courseRepository;
    
    @Autowired
    private StudentRepository studentRepository;
    
    public List<CourseEvaluation> findByStudentId(Long studentId) {
        return evaluationRepository.findByStudentIdOrderByCreateTimeDesc(studentId);
    }
    
    public List<CourseEvaluation> findByCourseId(Long courseId) {
        return evaluationRepository.findByCourseId(courseId);
    }
    
    public Optional<CourseEvaluation> findById(Long id) {
        return evaluationRepository.findById(id);
    }
    
    public boolean existsByCourseIdAndStudentId(Long courseId, Long studentId) {
        return evaluationRepository.existsByCourseIdAndStudentId(courseId, studentId);
    }
    
    public Double getAverageCourseRating(Long courseId) {
        return evaluationRepository.getAverageCourseRating(courseId);
    }
    
    public Double getAverageTeacherRating(Long teacherId) {
        return evaluationRepository.getAverageTeacherRating(teacherId);
    }
    
    @Transactional
    public CourseEvaluation save(CourseEvaluation evaluation) {
        return evaluationRepository.save(evaluation);
    }
    
    @Transactional
    public CourseEvaluation createEvaluation(Long courseId, Long studentId, Integer courseRating, 
                                              Integer teacherRating, String content) {
        Course course = courseRepository.findById(courseId).orElse(null);
        Student student = studentRepository.findById(studentId).orElse(null);
        
        if (course == null || student == null) {
            return null;
        }
        
        if (evaluationRepository.existsByCourseIdAndStudentId(courseId, studentId)) {
            return null;
        }
        
        CourseEvaluation evaluation = new CourseEvaluation();
        evaluation.setCourse(course);
        evaluation.setStudent(student);
        evaluation.setTeacher(course.getTeacher());
        evaluation.setCourseRating(courseRating);
        evaluation.setTeacherRating(teacherRating);
        evaluation.setContent(content);
        
        return evaluationRepository.save(evaluation);
    }
    
    @Transactional
    public void deleteById(Long id) {
        evaluationRepository.deleteById(id);
    }
}
