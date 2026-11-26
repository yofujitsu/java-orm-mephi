package ru.mephi.orm.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mephi.orm.entity.Course;

public interface CourseRepository extends JpaRepository<Course, Long> {
    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = {"teacher", "category"})
    org.springframework.data.domain.Page<Course> findAll(org.springframework.data.domain.Pageable pageable);
}

