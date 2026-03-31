package com.coursesystem.repository;

import com.coursesystem.entity.Grade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface GradeRepository extends JpaRepository<Grade, Long> {
    List<Grade> findByStudentId(Long studentId);
    List<Grade> findByCourseId(Long courseId);
    List<Grade> findByTeacherId(Long teacherId);
    List<Grade> findBySemester(String semester);
    List<Grade> findByAcademicYear(String academicYear);
    
    Optional<Grade> findByStudentIdAndCourseId(Long studentId, Long courseId);
    
    boolean existsByStudentIdAndCourseId(Long studentId, Long courseId);
    
    @Query("SELECT g FROM Grade g WHERE g.student.id = :studentId AND g.semester = :semester")
    List<Grade> findByStudentAndSemester(@Param("studentId") Long studentId, @Param("semester") String semester);
    
    @Query("SELECT AVG(g.totalScore) FROM Grade g WHERE g.student.id = :studentId")
    Double calculateAvgScoreByStudent(@Param("studentId") Long studentId);
}
