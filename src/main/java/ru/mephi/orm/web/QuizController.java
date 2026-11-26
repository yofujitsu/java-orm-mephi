package ru.mephi.orm.web;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import ru.mephi.orm.dto.Requests.*;
import ru.mephi.orm.dto.Views.*;
import ru.mephi.orm.service.QuizService;

@RestController
@RequestMapping("/api")
public class QuizController {
    private final QuizService quizzes;
    public QuizController(QuizService quizzes) { this.quizzes = quizzes; }

    @PostMapping("/modules/{id}/quiz")
    @ResponseStatus(HttpStatus.CREATED)
    public QuizView create(@PathVariable Long id, @Valid @RequestBody QuizInput input) {
        return quizzes.create(id, input);
    }

    @GetMapping("/modules/{id}/quiz")
    public QuizView byModule(@PathVariable Long id) {
        return quizzes.byModule(id);
    }

    @GetMapping("/quizzes/{id}/questions")
    public PageView<QuestionView> questions(@PathVariable Long id, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return quizzes.questions(id, Paging.of(page, size));
    }

    @PostMapping("/quizzes/{id}/questions")
    @ResponseStatus(HttpStatus.CREATED)
    public QuestionView addQuestion(@PathVariable Long id, @RequestParam Long teacherId, @Valid @RequestBody QuestionInput input) {
        return quizzes.addQuestion(id, teacherId, input);
    }

    @GetMapping("/questions/{id}")
    public QuestionView question(@PathVariable Long id) { return quizzes.question(id); }

    @PutMapping("/questions/{id}")
    public QuestionView updateQuestion(@PathVariable Long id, @RequestParam Long teacherId, @Valid @RequestBody QuestionInput input) {
        return quizzes.updateQuestion(id, teacherId, input);
    }

    @DeleteMapping("/questions/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteQuestion(@PathVariable Long id, @RequestParam Long teacherId) { quizzes.deleteQuestion(id, teacherId); }

    @GetMapping("/questions/{id}/options")
    public PageView<OptionView> options(@PathVariable Long id, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return quizzes.options(id, Paging.of(page, size));
    }

    @GetMapping("/quizzes/{id}")
    public QuizView get(@PathVariable Long id) {
        return quizzes.get(id);
    }

    @PutMapping("/quizzes/{id}")
    public QuizView update(@PathVariable Long id, @Valid @RequestBody QuizInput input) {
        return quizzes.update(id, input);
    }

    @DeleteMapping("/quizzes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, @RequestParam Long teacherId) {
        quizzes.delete(id, teacherId);
    }

    @PostMapping("/quizzes/{id}/submissions")
    @ResponseStatus(HttpStatus.CREATED)
    public QuizResult take(@PathVariable Long id, @Valid @RequestBody QuizAnswers input) {
        return quizzes.take(id, input);
    }

    @GetMapping("/quizzes/{id}/submissions")
    public PageView<QuizResult> results(@PathVariable Long id, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return quizzes.results(id, Paging.of(page, size));
    }

    @GetMapping("/users/{id}/quiz-results")
    public PageView<QuizResult> byStudent(@PathVariable Long id, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return quizzes.byStudent(id, Paging.of(page, size));
    }

}

