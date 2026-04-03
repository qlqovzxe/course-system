package com.coursesystem.repository;

import com.coursesystem.entity.Course;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
    Optional<Course> findByCourseNo(String courseNo);
    boolean existsByCourseNo(String courseNo);
    List<Course> findByTeacherId(Long teacherId);
    List<Course> findByCategoryId(Long categoryId);
    Page<Course> findByCategoryId(Long categoryId, Pageable pageable);
    List<Course> findByClassroomId(Long classroomId);
    List<Course> findBySemester(String semester);
    List<Course> findByStatus(Integer status);
    
    @Query("SELECT c FROM Course c WHERE c.name LIKE %:keyword% OR c.courseNo LIKE %:keyword%")
    List<Course> searchByKeyword(@Param("keyword") String keyword);
    
    @Query("SELECT c FROM Course c WHERE c.name LIKE %:keyword% OR c.courseNo LIKE %:keyword%")
    Page<Course> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);
    
    @Query("SELECT c FROM Course c WHERE c.currentStudents < c.maxStudents AND c.status = 1")
    List<Course> findAvailableCourses();
    
    @Query("SELECT c FROM Course c LEFT JOIN FETCH c.teacher LEFT JOIN FETCH c.category LEFT JOIN FETCH c.classroom WHERE c.id = :id")
    Optional<Course> findByIdWithDetails(@Param("id") Long id);
}
