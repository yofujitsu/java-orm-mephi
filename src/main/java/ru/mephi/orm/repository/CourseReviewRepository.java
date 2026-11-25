package ru.mephi.orm.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mephi.orm.entity.CourseReview;

public interface CourseReviewRepository extends JpaRepository<CourseReview, Long> {
    boolean existsByStudentIdAndCourseId(Long studentId, Long courseId);
    org.springframework.data.domain.Page<CourseReview> findByCourseId(Long courseId, org.springframework.data.domain.Pageable pageable);
}

