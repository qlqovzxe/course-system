package com.coursesystem.service;

import com.coursesystem.entity.Course;
import com.coursesystem.entity.Teacher;
import com.coursesystem.entity.CourseCategory;
import com.coursesystem.entity.Classroom;
import com.coursesystem.repository.CourseRepository;
import com.coursesystem.repository.TeacherRepository;
import com.coursesystem.repository.CourseCategoryRepository;
import com.coursesystem.repository.ClassroomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
public class CourseService {
    @Autowired
    private CourseRepository courseRepository;
    
    @Autowired
    private TeacherRepository teacherRepository;
    
    @Autowired
    private CourseCategoryRepository categoryRepository;
    
    @Autowired
    private ClassroomRepository classroomRepository;
    
    public List<Course> findAll() {
        return courseRepository.findAll();
    }
    
    public Page<Course> findAll(Pageable pageable) {
        return courseRepository.findAll(pageable);
    }
    
    public Optional<Course> findById(Long id) {
        return courseRepository.findById(id);
    }
    
    public Optional<Course> findByIdWithDetails(Long id) {
        return courseRepository.findByIdWithDetails(id);
    }
    
    public Optional<Course> findByCourseNo(String courseNo) {
        return courseRepository.findByCourseNo(courseNo);
    }
    
    @Transactional
    public Course save(Course course) {
        if (course.getTeacher() != null && course.getTeacher().getId() != null) {
            Teacher teacher = teacherRepository.findById(course.getTeacher().getId()).orElse(null);
            course.setTeacher(teacher);
        } else {
            course.setTeacher(null);
        }
        
        if (course.getCategory() != null && course.getCategory().getId() != null) {
            CourseCategory category = categoryRepository.findById(course.getCategory().getId()).orElse(null);
            course.setCategory(category);
        } else {
            course.setCategory(null);
        }
        
        if (course.getClassroom() != null && course.getClassroom().getId() != null) {
            Classroom classroom = classroomRepository.findById(course.getClassroom().getId()).orElse(null);
            course.setClassroom(classroom);
        } else {
            course.setClassroom(null);
        }
        
        return courseRepository.save(course);
    }
    
    public void deleteById(Long id) {
        courseRepository.deleteById(id);
    }
    
    public boolean existsByCourseNo(String courseNo) {
        return courseRepository.existsByCourseNo(courseNo);
    }
    
    public List<Course> findByTeacherId(Long teacherId) {
        return courseRepository.findByTeacherId(teacherId);
    }
    
    public List<Course> findByCategoryId(Long categoryId) {
        return courseRepository.findByCategoryId(categoryId);
    }
    
    public Page<Course> findByCategoryId(Long categoryId, Pageable pageable) {
        return courseRepository.findByCategoryId(categoryId, pageable);
    }
    
    public List<Course> findBySemester(String semester) {
        return courseRepository.findBySemester(semester);
    }
    
    public List<Course> findAvailableCourses() {
        return courseRepository.findAvailableCourses();
    }
    
    public List<Course> searchByKeyword(String keyword) {
        return courseRepository.searchByKeyword(keyword);
    }
    
    public Page<Course> searchCourses(String keyword, Pageable pageable) {
        if (keyword != null && !keyword.isEmpty()) {
            return courseRepository.searchByKeyword(keyword, pageable);
        }
        return courseRepository.findAll(pageable);
    }
    
    @Transactional
    public boolean incrementCurrentStudents(Long courseId) {
        Optional<Course> courseOpt = courseRepository.findById(courseId);
        if (courseOpt.isPresent()) {
            Course course = courseOpt.get();
            if (course.getCurrentStudents() < course.getMaxStudents()) {
                course.setCurrentStudents(course.getCurrentStudents() + 1);
                courseRepository.save(course);
                return true;
            }
        }
        return false;
    }
    
    @Transactional
    public boolean decrementCurrentStudents(Long courseId) {
        Optional<Course> courseOpt = courseRepository.findById(courseId);
        if (courseOpt.isPresent()) {
            Course course = courseOpt.get();
            if (course.getCurrentStudents() > 0) {
                course.setCurrentStudents(course.getCurrentStudents() - 1);
                courseRepository.save(course);
                return true;
            }
        }
        return false;
    }
}
