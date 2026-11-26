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
    private final QuestionRepository questions;
    private final AnswerOptionRepository options;
    private final Clock clock;
    public QuizService(Access access, QuizRepository quizzes, QuizSubmissionRepository results,
            QuestionRepository questions, AnswerOptionRepository options, Clock clock) {
        this.access = access; this.quizzes = quizzes; this.results = results;
        this.questions = questions; this.options = options; this.clock = clock;
    }
    public QuizView create(Long moduleId, @Valid QuizInput input) {
        Module module = access.require(Module.class, moduleId); access.teacher(module.getCourse(), input.teacherId());
        if (module.getQuiz() != null) throw new DomainException(DomainException.Kind.CONFLICT, "Module already has a quiz");
        Quiz quiz = new Quiz(); quiz.setModule(module); module.setQuiz(quiz); fill(quiz, input);
        return Views.of(quizzes.saveAndFlush(quiz));
    }
    public QuizView update(Long id, @Valid QuizInput input) {
        Quiz quiz = quizzes.findLockedById(id).orElseThrow(() -> new DomainException(DomainException.Kind.NOT_FOUND, "Quiz not found"));
        access.teacher(quiz.getModule().getCourse(), input.teacherId());
        if (results.findByQuizId(id, PageRequest.of(0, 1)).hasContent())
            throw new DomainException(DomainException.Kind.CONFLICT, "Cannot edit a quiz with results");
        quiz.getQuestions().clear();
        fill(quiz, input); quizzes.flush();
        return Views.of(quiz);
    }
    private void fill(Quiz quiz, QuizInput input) {
        quiz.setTitle(input.title());
        int orderIndex = 0;
        for (QuestionInput questionInput : input.questions()) {
            Question question = new Question(); question.setQuiz(quiz); question.setText(questionInput.text()); question.setOrderIndex(orderIndex++);
            fillOptions(question, questionInput.options());
            quiz.getQuestions().add(question);
        }
    }
    private void fillOptions(Question question, java.util.List<OptionInput> inputs) {
        if (inputs.stream().filter(OptionInput::correct).count() != 1)
            throw new IllegalArgumentException("Each question must have exactly one correct option");
        for (OptionInput input : inputs) {
            AnswerOption option = new AnswerOption(); option.setQuestion(question); option.setText(input.text()); option.setCorrect(input.correct());
            question.getOptions().add(option);
        }
    }
    private Quiz editableQuiz(Question question, Long teacherId) {
        Quiz quiz = quizzes.findLockedById(question.getQuiz().getId())
                .orElseThrow(() -> new DomainException(DomainException.Kind.NOT_FOUND, "Quiz not found"));
        access.teacher(quiz.getModule().getCourse(), teacherId);
        if (results.findByQuizId(quiz.getId(), PageRequest.of(0, 1)).hasContent())
            throw new DomainException(DomainException.Kind.CONFLICT, "Cannot edit a quiz with results");
        return quiz;
    }
    public QuestionView addQuestion(Long quizId, Long teacherId, @Valid QuestionInput input) {
        Quiz quiz = quizzes.findLockedById(quizId)
                .orElseThrow(() -> new DomainException(DomainException.Kind.NOT_FOUND, "Quiz not found"));
        access.teacher(quiz.getModule().getCourse(), teacherId);
        if (results.findByQuizId(quizId, PageRequest.of(0, 1)).hasContent())
            throw new DomainException(DomainException.Kind.CONFLICT, "Cannot edit a quiz with results");
        Question question = new Question(); question.setQuiz(quiz); question.setText(input.text());
        question.setOrderIndex(quiz.getQuestions().stream().map(Question::getOrderIndex).filter(java.util.Objects::nonNull).max(Integer::compareTo).orElse(quiz.getQuestions().size() - 1) + 1);
        fillOptions(question, input.options()); quiz.getQuestions().add(question); quizzes.flush();
        return Views.of(question);
    }
    public QuestionView updateQuestion(Long questionId, Long teacherId, @Valid QuestionInput input) {
        Question question = access.require(Question.class, questionId); editableQuiz(question, teacherId);
        question.setText(input.text()); question.getOptions().clear(); quizzes.flush();
        fillOptions(question, input.options()); quizzes.flush();
        return Views.of(question);
    }
    public void deleteQuestion(Long questionId, Long teacherId) {
        Question question = access.require(Question.class, questionId); Quiz quiz = editableQuiz(question, teacherId);
        quiz.getQuestions().remove(question); questions.delete(question); quizzes.flush();
    }
    @Transactional(readOnly = true)
    public PageView<QuestionView> questions(Long quizId, Pageable page) {
        access.require(Quiz.class, quizId);
        return PageView.of(questions.findByQuizId(quizId, page).map(Views::of));
    }
    @Transactional(readOnly = true)
    public QuestionView question(Long questionId) { return Views.of(access.require(Question.class, questionId)); }
    @Transactional(readOnly = true)
    public PageView<OptionView> options(Long questionId, Pageable page) {
        access.require(Question.class, questionId);
        return PageView.of(options.findByQuestionId(questionId, page).map(Views::of));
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
        Quiz quiz = quizzes.findLockedById(quizId).orElseThrow(() -> new DomainException(DomainException.Kind.NOT_FOUND, "Quiz not found"));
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

