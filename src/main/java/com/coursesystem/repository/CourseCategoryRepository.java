package com.coursesystem.repository;

import com.coursesystem.entity.CourseCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CourseCategoryRepository extends JpaRepository<CourseCategory, Long> {
    Optional<CourseCategory> findByName(String name);
    boolean existsByName(String name);
    List<CourseCategory> findByStatus(Integer status);
    List<CourseCategory> findAllByOrderBySortAsc();
}
