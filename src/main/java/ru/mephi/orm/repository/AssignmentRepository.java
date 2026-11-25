package ru.mephi.orm.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mephi.orm.entity.Assignment;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    org.springframework.data.domain.Page<Assignment> findByLessonId(Long lessonId, org.springframework.data.domain.Pageable pageable);
}

