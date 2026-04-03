package com.coursesystem.repository;

import com.coursesystem.entity.Teacher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface TeacherRepository extends JpaRepository<Teacher, Long> {
    Optional<Teacher> findByTeacherNo(String teacherNo);
    Optional<Teacher> findByUsername(String username);
    boolean existsByTeacherNo(String teacherNo);
    List<Teacher> findByDepartment(String department);
    List<Teacher> findByTitle(String title);
    Page<Teacher> findByRealNameContainingOrTeacherNoContaining(String realName, String teacherNo, Pageable pageable);
}
