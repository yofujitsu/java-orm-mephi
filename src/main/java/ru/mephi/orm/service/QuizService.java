package ru.mephi.orm.service;

import java.time.Clock;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import ru.mephi.orm.dto.Requests.*;
import ru.mephi.orm.dto.Views;
import ru.mephi.orm.dto.Views.*;
import ru.mephi.orm.entity.*;
import ru.mephi.orm.entity.Module;
import ru.mephi.orm.repository.*;

@Service
@Validated
@Transactional
public class QuizService {
    private final Access access;
    private final QuizRepository quizzes;
    private final QuizSubmissionRepository results;
    private final Clock clock;
    public QuizService(Access access, QuizRepository quizzes, QuizSubmissionRepository results, Clock clock) {
        this.access = access; this.quizzes = quizzes; this.results = results; this.clock = clock;
    }
    public QuizView create(Long moduleId, @Valid QuizInput input) {
        Module module = access.require(Module.class, moduleId); access.teacher(module.getCourse(), input.teacherId());
        if (module.getQuiz() != null) throw new DomainException(DomainException.Kind.CONFLICT, "Module already has a quiz");
        Quiz quiz = new Quiz(); quiz.setModule(module); module.setQuiz(quiz); fill(quiz, input);
        return Views.of(quizzes.saveAndFlush(quiz));
    }
    public QuizView update(Long id, @Valid QuizInput input) {
        Quiz quiz = access.require(Quiz.class, id); access.teacher(quiz.getModule().getCourse(), input.teacherId());
        if (results.findByQuizId(id, PageRequest.of(0, 1)).hasContent())
            throw new DomainException(DomainException.Kind.CONFLICT, "Cannot edit a quiz with results");
        quiz.getQuestions().clear();
        fill(quiz, input); quizzes.flush();
        return Views.of(quiz);
    }
    private void fill(Quiz quiz, QuizInput input) {
        quiz.setTitle(input.title());
        for (QuestionInput questionInput : input.questions()) {
            if (questionInput.options().stream().filter(OptionInput::correct).count() != 1)
                throw new IllegalArgumentException("Each question must have exactly one correct option");
            Question question = new Question(); question.setQuiz(quiz); question.setText(questionInput.text());
            for (OptionInput optionInput : questionInput.options()) {
                AnswerOption option = new AnswerOption(); option.setQuestion(question); option.setText(optionInput.text()); option.setCorrect(optionInput.correct());
                question.getOptions().add(option);
            }
            quiz.getQuestions().add(question);
        }
    }
    @Transactional(readOnly = true)
    public QuizView get(Long id) { return Views.of(access.require(Quiz.class, id)); }
    @Transactional(readOnly = true)
    public QuizView byModule(Long moduleId) {
        Quiz quiz = access.require(Module.class, moduleId).getQuiz();
        if (quiz == null) throw new DomainException(DomainException.Kind.NOT_FOUND, "Quiz not found");
        return Views.of(quiz);
    }
    public void delete(Long id, Long teacherId) {
        Quiz quiz = access.require(Quiz.class, id); access.teacher(quiz.getModule().getCourse(), teacherId);
        quiz.getModule().setQuiz(null);
        quizzes.delete(quiz); quizzes.flush();
    }
    public QuizResult take(Long quizId, @Valid QuizAnswers input) {
        Quiz quiz = access.require(Quiz.class, quizId);
        User student = access.student(quiz.getModule().getCourse(), input.studentId());
        int score = QuizScoring.score(quiz.getQuestions(), input.answers());
        QuizSubmission result = new QuizSubmission();
        result.setStudent(student); result.setQuiz(quiz); result.setScore(score); result.setTotalQuestions(quiz.getQuestions().size()); result.setTakenAt(clock.instant());
        return Views.of(results.saveAndFlush(result));
    }
    @Transactional(readOnly = true)
    public PageView<QuizResult> byStudent(Long id, Pageable page) {
        access.require(User.class, id); return PageView.of(results.findByStudentId(id, page).map(Views::of));
    }
    @Transactional(readOnly = true)
    public PageView<QuizResult> results(Long id, Pageable page) {
        access.require(Quiz.class, id); return PageView.of(results.findByQuizId(id, page).map(Views::of));
    }
}

