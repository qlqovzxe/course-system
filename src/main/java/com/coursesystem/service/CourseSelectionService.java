package com.coursesystem.service;

import com.coursesystem.entity.Course;
import com.coursesystem.entity.CourseSelection;
import com.coursesystem.entity.Student;
import com.coursesystem.repository.CourseSelectionRepository;
import com.coursesystem.repository.CourseRepository;
import com.coursesystem.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class CourseSelectionService {
    @Autowired
    private CourseSelectionRepository courseSelectionRepository;
    
    @Autowired
    private CourseRepository courseRepository;
    
    @Autowired
    private StudentRepository studentRepository;
    
    public List<CourseSelection> findAll() {
        return courseSelectionRepository.findAll();
    }
    
    public Page<CourseSelection> findAll(Pageable pageable) {
        return courseSelectionRepository.findAll(pageable);
    }
    
    public Optional<CourseSelection> findById(Long id) {
        return courseSelectionRepository.findById(id);
    }
    
    public List<CourseSelection> findByStudentId(Long studentId) {
        return courseSelectionRepository.findByStudentId(studentId);
    }
    
    public List<CourseSelection> findByCourseId(Long courseId) {
        return courseSelectionRepository.findByCourseId(courseId);
    }
    
    public List<CourseSelection> findByStatus(String status) {
        return courseSelectionRepository.findByStatus(status);
    }
    
    public List<CourseSelection> findByStudentIdAndStatus(Long studentId, String status) {
        return courseSelectionRepository.findByStudentIdAndStatus(studentId, status);
    }
    
    public Optional<CourseSelection> findByStudentIdAndCourseId(Long studentId, Long courseId) {
        return courseSelectionRepository.findByStudentIdAndCourseId(studentId, courseId);
    }
    
    public boolean existsByStudentIdAndCourseId(Long studentId, Long courseId) {
        return courseSelectionRepository.existsByStudentIdAndCourseId(studentId, courseId);
    }
    
    @Transactional
    public CourseSelection save(CourseSelection courseSelection) {
        return courseSelectionRepository.save(courseSelection);
    }
    
    public void deleteById(Long id) {
        courseSelectionRepository.deleteById(id);
    }
    
    @Transactional
    public boolean selectCourse(Long studentId, Long courseId) {
        if (existsByStudentIdAndCourseId(studentId, courseId)) {
            return false;
        }
        
        Optional<Course> courseOpt = courseRepository.findById(courseId);
        Optional<Student> studentOpt = studentRepository.findById(studentId);
        
        if (!courseOpt.isPresent() || !studentOpt.isPresent()) {
            return false;
        }
        
        Course course = courseOpt.get();
        if (course.getCurrentStudents() >= course.getMaxStudents()) {
            return false;
        }
        
        course.setCurrentStudents(course.getCurrentStudents() + 1);
        courseRepository.save(course);
        
        CourseSelection selection = new CourseSelection();
        selection.setStudent(studentOpt.get());
        selection.setCourse(course);
        selection.setStatus("approved");
        selection.setSelectTime(LocalDateTime.now());
        
        courseSelectionRepository.save(selection);
        return true;
    }
    
    @Transactional
    public boolean cancelCourse(Long studentId, Long courseId) {
        Optional<CourseSelection> selectionOpt = courseSelectionRepository.findByStudentIdAndCourseId(studentId, courseId);
        if (selectionOpt.isPresent()) {
            CourseSelection selection = selectionOpt.get();
            selection.setStatus("cancelled");
            selection.setCancelTime(LocalDateTime.now());
            courseSelectionRepository.save(selection);
            
            Course course = selection.getCourse();
            if (course.getCurrentStudents() > 0) {
                course.setCurrentStudents(course.getCurrentStudents() - 1);
                courseRepository.save(course);
            }
            return true;
        }
        return false;
    }
    
    @Transactional
    public void cancelSelection(Long selectionId) {
        Optional<CourseSelection> selectionOpt = courseSelectionRepository.findById(selectionId);
        if (selectionOpt.isPresent()) {
            CourseSelection selection = selectionOpt.get();
            selection.setStatus("cancelled");
            selection.setCancelTime(LocalDateTime.now());
            courseSelectionRepository.save(selection);
            
            Course course = selection.getCourse();
            if (course.getCurrentStudents() > 0) {
                course.setCurrentStudents(course.getCurrentStudents() - 1);
                courseRepository.save(course);
            }
        }
    }
    
    @Transactional
    public boolean approveSelection(Long selectionId) {
        Optional<CourseSelection> selectionOpt = courseSelectionRepository.findById(selectionId);
        if (selectionOpt.isPresent()) {
            CourseSelection selection = selectionOpt.get();
            if ("pending".equals(selection.getStatus())) {
                selection.setStatus("approved");
                courseSelectionRepository.save(selection);
                return true;
            }
        }
        return false;
    }
    
    @Transactional
    public boolean rejectSelection(Long selectionId) {
        Optional<CourseSelection> selectionOpt = courseSelectionRepository.findById(selectionId);
        if (selectionOpt.isPresent()) {
            CourseSelection selection = selectionOpt.get();
            if ("pending".equals(selection.getStatus())) {
                selection.setStatus("rejected");
                courseSelectionRepository.save(selection);
                
                Course course = selection.getCourse();
                if (course.getCurrentStudents() > 0) {
                    course.setCurrentStudents(course.getCurrentStudents() - 1);
                    courseRepository.save(course);
                }
                return true;
            }
        }
        return false;
    }
}
