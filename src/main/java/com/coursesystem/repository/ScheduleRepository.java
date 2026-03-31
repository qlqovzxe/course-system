package com.coursesystem.repository;

import com.coursesystem.entity.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ScheduleRepository extends JpaRepository<Schedule, Long> {
    List<Schedule> findByCourseId(Long courseId);
    List<Schedule> findByClassroomId(Long classroomId);
    List<Schedule> findByTeacherId(Long teacherId);
    List<Schedule> findBySemester(String semester);
    List<Schedule> findByWeekDay(String weekDay);
    
    @Query("SELECT s FROM Schedule s WHERE s.course.id IN (SELECT cs.course.id FROM CourseSelection cs WHERE cs.student.id = :studentId AND cs.status = 'approved')")
    List<Schedule> findByStudentId(@Param("studentId") Long studentId);
}
