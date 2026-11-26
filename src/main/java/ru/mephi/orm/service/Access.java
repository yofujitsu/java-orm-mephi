package ru.mephi.orm.service;

import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Component;
import ru.mephi.orm.entity.*;
import ru.mephi.orm.repository.EnrollmentRepository;
import static ru.mephi.orm.service.DomainException.Kind.*;

@Component
public class Access {
    private final EntityManager em;
    private final EnrollmentRepository enrollments;

    public Access(EntityManager em, EnrollmentRepository enrollments) {
        this.em = em;
        this.enrollments = enrollments;
    }
    public <T> T require(Class<T> type, Long id) {
        if (id == null || id <= 0) throw new IllegalArgumentException("ID must be positive");
        T entity = em.find(type, id);
        if (entity == null) throw new DomainException(NOT_FOUND, type.getSimpleName() + " not found: " + id);
        return entity;
    }
    public User role(Long id, Role role) {
        User user = require(User.class, id);
        if (user.getRole() != role) throw new DomainException(FORBIDDEN, "Required role: " + role);
        return user;
    }
    public void teacher(Course course, Long teacherId) {
        role(teacherId, Role.TEACHER);
        if (!course.getTeacher().getId().equals(teacherId)) throw new DomainException(FORBIDDEN, "Only this course's teacher may change it");
    }
    public User student(Course course, Long studentId) {
        User user = role(studentId, Role.STUDENT);
        if (!enrollments.existsByStudentIdAndCourseIdAndStatus(studentId, course.getId(), EnrollmentStatus.ACTIVE))
            throw new DomainException(FORBIDDEN, "Active enrollment required");
        return user;
    }
}

