package ru.mephi.orm.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mephi.orm.entity.Quiz;

public interface QuizRepository extends JpaRepository<Quiz, Long> {
}

