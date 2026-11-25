package ru.mephi.orm.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.Clock;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.mephi.orm.dto.Requests.*;
import ru.mephi.orm.entity.Role;
import ru.mephi.orm.repository.UserRepository;
import ru.mephi.orm.service.*;

@Component
@Profile("demo")
public class DemoDataInitializer implements CommandLineRunner {
    private static final Logger LOG = LoggerFactory.getLogger(DemoDataInitializer.class);
    private final UserRepository users;
    private final PeopleService people;
    private final CatalogService catalog;
    private final CourseService courses;
    private final EnrollmentService enrollments;
    private final AssignmentService assignments;
    private final QuizService quizzes;
    private final ReviewService reviews;
    private final ScheduleService schedule;
    private final Clock clock;

    public DemoDataInitializer(UserRepository users, PeopleService people, CatalogService catalog, CourseService courses,
            EnrollmentService enrollments, AssignmentService assignments, QuizService quizzes, ReviewService reviews, ScheduleService schedule, Clock clock) {
        this.users = users; this.people = people; this.catalog = catalog; this.courses = courses;
        this.enrollments = enrollments; this.assignments = assignments; this.quizzes = quizzes;
        this.reviews = reviews; this.schedule = schedule; this.clock = clock;
    }

    @Override
    @Transactional
    public void run(String... args) {
        // shortcut: demo is seeded atomically once; use a fresh demo database to restore manually edited fixtures.
        if (users.existsByEmail("teacher@demo.local")) return;
        long teacher = people.create(new UserInput("Преподаватель", "teacher@demo.local", Role.TEACHER)).id();
        long student = people.create(new UserInput("Студент", "student@demo.local", Role.STUDENT)).id();
        long secondStudent = people.create(new UserInput("Второй студент", "student2@demo.local", Role.STUDENT)).id();
        people.putProfile(student, new ProfileInput("Изучаю JPA и Hibernate", null));
        long category = catalog.saveCategory(null, new NameInput("Программирование")).id();
        long tag = catalog.saveTag(null, new NameInput("Hibernate")).id();
        long course = courses.create(new CourseInput("Основы Hibernate", "Практика ORM на PostgreSQL", teacher, category, Set.of(tag))).id();
        long module = courses.addModule(course, new ModuleInput(teacher, "Сущности и связи", 0)).id();
        long lesson = courses.addLesson(module, new LessonInput(teacher, "JPA-модель", "Изучите Entity, Id и связи", null, 0)).id();
        long next = courses.addModule(course, new ModuleInput(teacher, "Транзакции и загрузка", 1)).id();
        courses.addLesson(next, new LessonInput(teacher, "Lazy loading", "Сравните ленивую загрузку и JOIN FETCH", null, 0));
        enrollments.enroll(course, new EnrollmentInput(student));
        enrollments.enroll(course, new EnrollmentInput(secondStudent));
        var future = clock.instant().plus(30, ChronoUnit.DAYS);
        long assignment = assignments.create(lesson, new AssignmentInput(teacher, "Свяжите курс и урок", "Создайте JPA-сущности", future, 10)).id();
        long submission = assignments.submit(assignment, new SubmissionInput(student, "Использую OneToMany и ManyToOne")).id();
        assignments.grade(submission, new GradeInput(teacher, 9, "Верно, проверьте каскады"));
        var quiz = quizzes.create(module, new QuizInput(teacher, "Основы ORM", List.of(new QuestionInput("Что делает ORM?",
                List.of(new OptionInput("Связывает объекты и таблицы", true), new OptionInput("Заменяет HTTP", false))))));
        var question = quiz.questions().get(0);
        quizzes.take(quiz.id(), new QuizAnswers(student, Map.of(question.id(), question.options().get(0).id())));
        reviews.create(course, new ReviewInput(student, 5, "Полезная практика"));
        schedule.create(lesson, new SessionInput(teacher, future, future.plus(1, ChronoUnit.HOURS), "https://example.org/lesson"));
        LOG.info("Demo ready: teacherId={}, studentId={}, secondStudentId={}, courseId={}, assignmentId={}, quizId={}",
                teacher, student, secondStudent, course, assignment, quiz.id());
    }
}
