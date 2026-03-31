package com.coursesystem.service;

import com.coursesystem.entity.Schedule;
import com.coursesystem.repository.ScheduleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class ScheduleService {
    @Autowired
    private ScheduleRepository scheduleRepository;
    
    public List<Schedule> findAll() {
        return scheduleRepository.findAll();
    }
    
    public Optional<Schedule> findById(Long id) {
        return scheduleRepository.findById(id);
    }
    
    public List<Schedule> findByCourseId(Long courseId) {
        return scheduleRepository.findByCourseId(courseId);
    }
    
    public List<Schedule> findByClassroomId(Long classroomId) {
        return scheduleRepository.findByClassroomId(classroomId);
    }
    
    public List<Schedule> findByTeacherId(Long teacherId) {
        return scheduleRepository.findByTeacherId(teacherId);
    }
    
    public List<Schedule> findBySemester(String semester) {
        return scheduleRepository.findBySemester(semester);
    }
    
    public List<Schedule> findByStudentId(Long studentId) {
        return scheduleRepository.findByStudentId(studentId);
    }
    
    public Schedule save(Schedule schedule) {
        return scheduleRepository.save(schedule);
    }
    
    public void deleteById(Long id) {
        scheduleRepository.deleteById(id);
    }
}
