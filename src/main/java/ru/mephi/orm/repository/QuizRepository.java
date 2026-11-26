package ru.mephi.orm.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.mephi.orm.entity.Quiz;
import jakarta.persistence.LockModeType;

public interface QuizRepository extends JpaRepository<Quiz, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select q from Quiz q where q.id = :id")
    java.util.Optional<Quiz> findLockedById(@Param("id") Long id);
}

