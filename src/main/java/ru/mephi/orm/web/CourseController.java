package ru.mephi.orm.web;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import ru.mephi.orm.dto.Requests.*;
import ru.mephi.orm.dto.Views.*;
import ru.mephi.orm.service.CourseService;

@RestController
@RequestMapping("/api")
public class CourseController {
    private final CourseService courses;
    public CourseController(CourseService courses) { this.courses = courses; }

    @PostMapping("/courses")
    @ResponseStatus(HttpStatus.CREATED)
    public CourseView create(@Valid @RequestBody CourseInput input) {
        return courses.create(input);
    }

    @GetMapping("/courses")
    public PageView<CourseView> list(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return courses.list(Paging.of(page, size));
    }

    @GetMapping("/courses/{id}")
    public CourseDetails get(@PathVariable Long id) {
        return courses.get(id);
    }

    @PutMapping("/courses/{id}")
    public CourseView update(@PathVariable Long id, @RequestParam Long teacherId, @Valid @RequestBody CourseInput input) {
        return courses.update(id, teacherId, input);
    }

    @DeleteMapping("/courses/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, @RequestParam Long teacherId) {
        courses.delete(id, teacherId);
    }

    @PostMapping("/courses/{id}/modules")
    @ResponseStatus(HttpStatus.CREATED)
    public ModuleView addModule(@PathVariable Long id, @Valid @RequestBody ModuleInput input) {
        return courses.addModule(id, input);
    }

    @GetMapping("/courses/{id}/modules")
    public PageView<ModuleView> modules(@PathVariable Long id, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return courses.modules(id, Paging.of(page, size));
    }

    @GetMapping("/modules/{id}")
    public ModuleView module(@PathVariable Long id) {
        return courses.module(id);
    }

    @PutMapping("/modules/{id}")
    public ModuleView updateModule(@PathVariable Long id, @Valid @RequestBody ModuleInput input) {
        return courses.updateModule(id, input);
    }

    @DeleteMapping("/modules/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteModule(@PathVariable Long id, @RequestParam Long teacherId) {
        courses.deleteModule(id, teacherId);
    }

    @PostMapping("/modules/{id}/lessons")
    @ResponseStatus(HttpStatus.CREATED)
    public LessonView addLesson(@PathVariable Long id, @Valid @RequestBody LessonInput input) {
        return courses.addLesson(id, input);
    }

    @GetMapping("/modules/{id}/lessons")
    public PageView<LessonView> lessons(@PathVariable Long id, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return courses.lessons(id, Paging.of(page, size));
    }

    @GetMapping("/lessons/{id}")
    public LessonView lesson(@PathVariable Long id) {
        return courses.lesson(id);
    }

    @PutMapping("/lessons/{id}")
    public LessonView updateLesson(@PathVariable Long id, @Valid @RequestBody LessonInput input) {
        return courses.updateLesson(id, input);
    }

    @DeleteMapping("/lessons/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteLesson(@PathVariable Long id, @RequestParam Long teacherId) {
        courses.deleteLesson(id, teacherId);
    }

}

