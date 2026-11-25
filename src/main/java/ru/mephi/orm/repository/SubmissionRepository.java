package ru.mephi.orm.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mephi.orm.entity.Submission;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    boolean existsByStudentIdAndAssignmentId(Long studentId, Long assignmentId);
    org.springframework.data.domain.Page<Submission> findByStudentId(Long studentId, org.springframework.data.domain.Pageable pageable);
    org.springframework.data.domain.Page<Submission> findByAssignmentId(Long assignmentId, org.springframework.data.domain.Pageable pageable);
}

