package ru.mephi.orm.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mephi.orm.entity.LessonSession;

public interface LessonSessionRepository extends JpaRepository<LessonSession, Long> {
    org.springframework.data.domain.Page<LessonSession> findByLessonId(Long lessonId, org.springframework.data.domain.Pageable pageable);
}

