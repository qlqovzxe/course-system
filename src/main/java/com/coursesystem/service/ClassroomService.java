package com.coursesystem.service;

import com.coursesystem.entity.Classroom;
import com.coursesystem.repository.ClassroomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class ClassroomService {
    @Autowired
    private ClassroomRepository classroomRepository;
    
    public List<Classroom> findAll() {
        return classroomRepository.findAll();
    }
    
    public Page<Classroom> findAll(Pageable pageable) {
        return classroomRepository.findAll(pageable);
    }
    
    public Optional<Classroom> findById(Long id) {
        return classroomRepository.findById(id);
    }
    
    public Optional<Classroom> findByRoomNo(String roomNo) {
        return classroomRepository.findByRoomNo(roomNo);
    }
    
    public Classroom save(Classroom classroom) {
        return classroomRepository.save(classroom);
    }
    
    public void deleteById(Long id) {
        classroomRepository.deleteById(id);
    }
    
    public boolean existsByRoomNo(String roomNo) {
        return classroomRepository.existsByRoomNo(roomNo);
    }
    
    public List<Classroom> findByBuilding(String building) {
        return classroomRepository.findByBuilding(building);
    }
    
    public List<Classroom> findByRoomType(String roomType) {
        return classroomRepository.findByRoomType(roomType);
    }
    
    public List<Classroom> findByStatus(Integer status) {
        return classroomRepository.findByStatus(status);
    }
}
