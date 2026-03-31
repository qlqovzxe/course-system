package com.coursesystem.repository;

import com.coursesystem.entity.Classroom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ClassroomRepository extends JpaRepository<Classroom, Long> {
    Optional<Classroom> findByRoomNo(String roomNo);
    boolean existsByRoomNo(String roomNo);
    List<Classroom> findByBuilding(String building);
    List<Classroom> findByRoomType(String roomType);
    List<Classroom> findByStatus(Integer status);
}
