package com.coursesystem.repository;

import com.coursesystem.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByStudentNo(String studentNo);
    boolean existsByStudentNo(String studentNo);
    List<Student> findByClassName(String className);
    List<Student> findByMajor(String major);
    List<Student> findByDepartment(String department);
}
