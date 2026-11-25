package ru.mephi.orm.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mephi.orm.entity.Enrollment;
import ru.mephi.orm.entity.EnrollmentStatus;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    boolean existsByStudentIdAndCourseId(Long studentId, Long courseId);
    boolean existsByStudentIdAndCourseIdAndStatus(Long studentId, Long courseId, EnrollmentStatus status);
    java.util.Optional<Enrollment> findByStudentIdAndCourseId(Long studentId, Long courseId);
    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = {"student"})
    org.springframework.data.domain.Page<Enrollment> findByCourseId(Long courseId, org.springframework.data.domain.Pageable pageable);
    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = {"course", "course.teacher", "course.category"})
    org.springframework.data.domain.Page<Enrollment> findByStudentId(Long studentId, org.springframework.data.domain.Pageable pageable);
}

