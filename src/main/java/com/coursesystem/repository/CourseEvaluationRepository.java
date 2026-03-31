package com.coursesystem.repository;

import com.coursesystem.entity.CourseEvaluation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CourseEvaluationRepository extends JpaRepository<CourseEvaluation, Long> {
    List<CourseEvaluation> findByCourseId(Long courseId);
    List<CourseEvaluation> findByStudentId(Long studentId);
    List<CourseEvaluation> findByTeacherId(Long teacherId);
    Optional<CourseEvaluation> findByCourseIdAndStudentId(Long courseId, Long studentId);
    boolean existsByCourseIdAndStudentId(Long courseId, Long studentId);
    
    @Query("SELECT AVG(e.courseRating) FROM CourseEvaluation e WHERE e.course.id = :courseId")
    Double getAverageCourseRating(@Param("courseId") Long courseId);
    
    @Query("SELECT AVG(e.teacherRating) FROM CourseEvaluation e WHERE e.teacher.id = :teacherId")
    Double getAverageTeacherRating(@Param("teacherId") Long teacherId);
    
    @Query("SELECT e FROM CourseEvaluation e WHERE e.student.id = :studentId ORDER BY e.createTime DESC")
    List<CourseEvaluation> findByStudentIdOrderByCreateTimeDesc(@Param("studentId") Long studentId);
}
