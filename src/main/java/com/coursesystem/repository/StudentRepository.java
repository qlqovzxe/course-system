package com.coursesystem.repository;

import com.coursesystem.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByStudentNo(String studentNo);
    Optional<Student> findByUsername(String username);
    boolean existsByStudentNo(String studentNo);
    List<Student> findByClassName(String className);
    List<Student> findByMajor(String major);
    List<Student> findByDepartment(String department);
    Page<Student> findByRealNameContainingOrStudentNoContaining(String realName, String studentNo, Pageable pageable);
}
