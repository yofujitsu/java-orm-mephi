package ru.mephi.orm.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.mephi.orm.entity.Assignment;
import jakarta.persistence.LockModeType;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    org.springframework.data.domain.Page<Assignment> findByLessonId(Long lessonId, org.springframework.data.domain.Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Assignment a where a.id = :id")
    java.util.Optional<Assignment> findLockedById(@Param("id") Long id);
}

