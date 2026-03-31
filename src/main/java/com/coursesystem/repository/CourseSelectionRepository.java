package com.coursesystem.repository;

import com.coursesystem.entity.CourseSelection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CourseSelectionRepository extends JpaRepository<CourseSelection, Long> {
    List<CourseSelection> findByStudentId(Long studentId);
    List<CourseSelection> findByCourseId(Long courseId);
    List<CourseSelection> findByStatus(String status);
    List<CourseSelection> findByStudentIdAndStatus(Long studentId, String status);
    List<CourseSelection> findByCourseIdAndStatus(Long courseId, String status);
    
    Optional<CourseSelection> findByStudentIdAndCourseId(Long studentId, Long courseId);
    
    boolean existsByStudentIdAndCourseId(Long studentId, Long courseId);
    
    @Query("SELECT cs FROM CourseSelection cs WHERE cs.student.id = :studentId AND cs.course.id = :courseId AND cs.status = :status")
    Optional<CourseSelection> findByStudentAndCourseAndStatus(@Param("studentId") Long studentId, @Param("courseId") Long courseId, @Param("status") String status);
}
