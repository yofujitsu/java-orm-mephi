package ru.mephi.orm.web;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import ru.mephi.orm.dto.Requests.*;
import ru.mephi.orm.dto.Views.*;
import ru.mephi.orm.service.AssignmentService;

@RestController
@RequestMapping("/api")
public class AssignmentController {
    private final AssignmentService assignments;
    public AssignmentController(AssignmentService assignments) { this.assignments = assignments; }

    @PostMapping("/lessons/{id}/assignments")
    @ResponseStatus(HttpStatus.CREATED)
    public AssignmentView create(@PathVariable Long id, @Valid @RequestBody AssignmentInput input) {
        return assignments.create(id, input);
    }

    @GetMapping("/lessons/{id}/assignments")
    public PageView<AssignmentView> list(@PathVariable Long id, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return assignments.list(id, Paging.of(page, size));
    }

    @GetMapping("/assignments/{id}")
    public AssignmentView get(@PathVariable Long id) {
        return assignments.get(id);
    }

    @PutMapping("/assignments/{id}")
    public AssignmentView update(@PathVariable Long id, @Valid @RequestBody AssignmentInput input) {
        return assignments.update(id, input);
    }

    @DeleteMapping("/assignments/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, @RequestParam Long teacherId) {
        assignments.delete(id, teacherId);
    }

    @PostMapping("/assignments/{id}/submissions")
    @ResponseStatus(HttpStatus.CREATED)
    public SubmissionView submit(@PathVariable Long id, @Valid @RequestBody SubmissionInput input) {
        return assignments.submit(id, input);
    }

    @GetMapping("/assignments/{id}/submissions")
    public PageView<SubmissionView> byAssignment(@PathVariable Long id, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return assignments.byAssignment(id, Paging.of(page, size));
    }

    @GetMapping("/users/{id}/submissions")
    public PageView<SubmissionView> byStudent(@PathVariable Long id, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return assignments.byStudent(id, Paging.of(page, size));
    }

    @GetMapping("/submissions/{id}")
    public SubmissionView submission(@PathVariable Long id) {
        return assignments.submission(id);
    }

    @PatchMapping("/submissions/{id}/grade")
    public SubmissionView grade(@PathVariable Long id, @Valid @RequestBody GradeInput input) {
        return assignments.grade(id, input);
    }

}

