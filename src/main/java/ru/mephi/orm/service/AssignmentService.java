package ru.mephi.orm.service;

import java.time.Clock;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.data.domain.Pageable;
import ru.mephi.orm.dto.Requests.*;
import ru.mephi.orm.dto.Views;
import ru.mephi.orm.dto.Views.*;
import ru.mephi.orm.entity.*;
import ru.mephi.orm.repository.*;

@Service
@Validated
@Transactional
public class AssignmentService {
    private final Access access;
    private final AssignmentRepository assignments;
    private final SubmissionRepository submissions;
    private final Clock clock;
    public AssignmentService(Access access, AssignmentRepository assignments, SubmissionRepository submissions, Clock clock) {
        this.access = access; this.assignments = assignments; this.submissions = submissions; this.clock = clock;
    }
    public AssignmentView create(Long lessonId, @Valid AssignmentInput input) {
        Lesson lesson = access.require(Lesson.class, lessonId); access.teacher(lesson.getModule().getCourse(), input.teacherId());
        Assignment assignment = new Assignment(); assignment.setLesson(lesson); fill(assignment, input); lesson.getAssignments().add(assignment);
        return Views.of(assignments.saveAndFlush(assignment));
    }
    public AssignmentView update(Long id, @Valid AssignmentInput input) {
        Assignment assignment = assignments.findLockedById(id).orElseThrow(() -> new DomainException(DomainException.Kind.NOT_FOUND, "Assignment not found"));
        access.teacher(assignment.getLesson().getModule().getCourse(), input.teacherId());
        if (input.maxScore() != assignment.getMaxScore() && submissions.findByAssignmentId(id, org.springframework.data.domain.PageRequest.of(0, 1)).hasContent())
            throw new DomainException(DomainException.Kind.CONFLICT, "Cannot change maximum score after submissions");
        fill(assignment, input); assignments.flush();
        return Views.of(assignment);
    }
    private void fill(Assignment assignment, AssignmentInput input) {
        assignment.setTitle(input.title()); assignment.setDescription(input.description()); assignment.setDueDate(input.dueDate()); assignment.setMaxScore(input.maxScore());
    }
    @Transactional(readOnly = true)
    public AssignmentView get(Long id) { return Views.of(access.require(Assignment.class, id)); }
    @Transactional(readOnly = true)
    public PageView<AssignmentView> list(Long lessonId, Pageable page) {
        access.require(Lesson.class, lessonId);
        return PageView.of(assignments.findByLessonId(lessonId, page).map(Views::of));
    }
    public void delete(Long id, Long teacherId) {
        Assignment assignment = access.require(Assignment.class, id); access.teacher(assignment.getLesson().getModule().getCourse(), teacherId);
        assignment.getLesson().getAssignments().remove(assignment);
        assignments.delete(assignment); assignments.flush();
    }
    public SubmissionView submit(Long assignmentId, @Valid SubmissionInput input) {
        Assignment assignment = assignments.findLockedById(assignmentId).orElseThrow(() -> new DomainException(DomainException.Kind.NOT_FOUND, "Assignment not found"));
        User student = access.student(assignment.getLesson().getModule().getCourse(), input.studentId());
        if (submissions.existsByStudentIdAndAssignmentId(student.getId(), assignmentId))
            throw new DomainException(DomainException.Kind.CONFLICT, "Only one submission per assignment is allowed");
        var submittedAt = clock.instant();
        if (submittedAt.isAfter(assignment.getDueDate())) throw new IllegalArgumentException("Assignment deadline has passed");
        Submission submission = new Submission();
        submission.setStudent(student); submission.setAssignment(assignment); submission.setContent(input.content());
        submission.setSubmittedAt(submittedAt); submission.setStatus(SubmissionStatus.SUBMITTED);
        return Views.of(submissions.saveAndFlush(submission));
    }
    public SubmissionView grade(Long id, @Valid GradeInput input) {
        Submission submission = access.require(Submission.class, id);
        Assignment assignment = submission.getAssignment();
        access.teacher(assignment.getLesson().getModule().getCourse(), input.teacherId());
        if (input.score() > assignment.getMaxScore()) throw new IllegalArgumentException("Score exceeds maximum");
        submission.setScore(input.score()); submission.setFeedback(input.feedback()); submission.setStatus(SubmissionStatus.GRADED);
        submissions.flush();
        return Views.of(submission);
    }
    @Transactional(readOnly = true)
    public SubmissionView submission(Long id) { return Views.of(access.require(Submission.class, id)); }
    @Transactional(readOnly = true)
    public PageView<SubmissionView> byAssignment(Long id, Pageable page) {
        access.require(Assignment.class, id);
        return PageView.of(submissions.findByAssignmentId(id, page).map(Views::of));
    }
    @Transactional(readOnly = true)
    public PageView<SubmissionView> byStudent(Long id, Pageable page) {
        access.require(User.class, id);
        return PageView.of(submissions.findByStudentId(id, page).map(Views::of));
    }
}

