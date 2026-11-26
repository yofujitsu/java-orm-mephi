package ru.mephi.orm.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mephi.orm.entity.Question;

public interface QuestionRepository extends JpaRepository<Question, Long> {
    org.springframework.data.domain.Page<Question> findByQuizId(Long quizId, org.springframework.data.domain.Pageable pageable);
}

