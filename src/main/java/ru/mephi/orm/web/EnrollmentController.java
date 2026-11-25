package ru.mephi.orm.web;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import ru.mephi.orm.dto.Requests.*;
import ru.mephi.orm.dto.Views.*;
import ru.mephi.orm.service.EnrollmentService;

@RestController
@RequestMapping("/api")
public class EnrollmentController {
    private final EnrollmentService enrollments;
    public EnrollmentController(EnrollmentService enrollments) { this.enrollments = enrollments; }

    @PostMapping("/courses/{id}/enrollments")
    @ResponseStatus(HttpStatus.CREATED)
    public EnrollmentView enroll(@PathVariable Long id, @Valid @RequestBody EnrollmentInput input) {
        return enrollments.enroll(id, input);
    }

    @DeleteMapping("/courses/{id}/enrollments/{studentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unenroll(@PathVariable Long id, @PathVariable Long studentId) {
        enrollments.unenroll(id, studentId);
    }

    @GetMapping("/courses/{id}/students")
    public PageView<UserView> students(@PathVariable Long id, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return enrollments.students(id, Paging.of(page, size));
    }

    @GetMapping("/users/{id}/courses")
    public PageView<CourseView> courses(@PathVariable Long id, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return enrollments.courses(id, Paging.of(page, size));
    }

}

