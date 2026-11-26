package ru.mephi.orm.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mephi.orm.entity.QuizSubmission;

public interface QuizSubmissionRepository extends JpaRepository<QuizSubmission, Long> {
    org.springframework.data.domain.Page<QuizSubmission> findByStudentId(Long studentId, org.springframework.data.domain.Pageable pageable);
    org.springframework.data.domain.Page<QuizSubmission> findByQuizId(Long quizId, org.springframework.data.domain.Pageable pageable);
}

