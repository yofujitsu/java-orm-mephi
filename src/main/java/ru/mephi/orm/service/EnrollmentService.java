package ru.mephi.orm.service;

import java.time.Clock;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.data.domain.Pageable;
import ru.mephi.orm.dto.Requests.EnrollmentInput;
import ru.mephi.orm.dto.Views;
import ru.mephi.orm.dto.Views.*;
import ru.mephi.orm.entity.*;
import ru.mephi.orm.repository.EnrollmentRepository;

@Service
@Validated
@Transactional
public class EnrollmentService {
    private final Access access;
    private final EnrollmentRepository enrollments;
    private final Clock clock;
    public EnrollmentService(Access access, EnrollmentRepository enrollments, Clock clock) {
        this.access = access; this.enrollments = enrollments; this.clock = clock;
    }
    public EnrollmentView enroll(Long courseId, @Valid EnrollmentInput input) {
        Course course = access.require(Course.class, courseId);
        User student = access.role(input.studentId(), Role.STUDENT);
        if (enrollments.existsByStudentIdAndCourseId(student.getId(), courseId))
            throw new DomainException(DomainException.Kind.CONFLICT, "Already enrolled");
        Enrollment enrollment = new Enrollment();
        enrollment.setCourse(course); enrollment.setStudent(student); enrollment.setEnrolledAt(clock.instant()); enrollment.setStatus(EnrollmentStatus.ACTIVE);
        return Views.of(enrollments.saveAndFlush(enrollment));
    }
    public void unenroll(Long courseId, Long studentId) {
        Enrollment enrollment = enrollments.findByStudentIdAndCourseId(studentId, courseId)
                .orElseThrow(() -> new DomainException(DomainException.Kind.NOT_FOUND, "Enrollment not found"));
        enrollments.delete(enrollment);
    }
    @Transactional(readOnly = true)
    public PageView<UserView> students(Long courseId, Pageable page) {
        access.require(Course.class, courseId);
        return PageView.of(enrollments.findByCourseId(courseId, page).map(e -> Views.of(e.getStudent())));
    }
    @Transactional(readOnly = true)
    public PageView<CourseView> courses(Long studentId, Pageable page) {
        access.require(User.class, studentId);
        return PageView.of(enrollments.findByStudentId(studentId, page).map(e -> Views.of(e.getCourse())));
    }
}

