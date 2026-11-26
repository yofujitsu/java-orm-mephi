package ru.mephi.orm.dto;

import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.Page;
import ru.mephi.orm.entity.*;
import ru.mephi.orm.entity.Module;

public final class Views {
    private Views() {}
    public record PageView<T>(List<T> content, long totalElements, int page, int size) {
        public static <T> PageView<T> of(Page<T> page) {
            return new PageView<>(page.getContent(), page.getTotalElements(), page.getNumber(), page.getSize());
        }
    }
    public record UserView(Long id, String name, String email, Role role) {}
    public record ProfileView(Long id, Long userId, String bio, String avatarUrl) {}
    public record NameView(Long id, String name) {}
    public record CourseView(Long id, String title, String description, Long teacherId, Long categoryId) {}
    public record CourseDetails(Long id, String title, String description, Long teacherId, Long categoryId, List<ModuleDetails> modules, List<NameView> tags) {}
    public record ModuleView(Long id, Long courseId, String title, int orderIndex) {}
    public record ModuleDetails(Long id, String title, int orderIndex, List<LessonView> lessons) {}
    public record LessonView(Long id, Long moduleId, String title, String content, String videoUrl, int orderIndex) {}
    public record EnrollmentView(Long id, Long studentId, Long courseId, Instant enrolledAt, EnrollmentStatus status) {}
    public record AssignmentView(Long id, Long lessonId, String title, String description, Instant dueDate, int maxScore) {}
    public record SubmissionView(Long id, Long studentId, Long assignmentId, String content, Instant submittedAt, Integer score, String feedback, SubmissionStatus status) {}
    public record OptionView(Long id, String text) {}
    public record QuestionView(Long id, String text, int orderIndex, List<OptionView> options) {}
    public record QuizView(Long id, Long moduleId, String title, List<QuestionView> questions) {}
    public record QuizResult(Long id, Long studentId, Long quizId, int score, int totalQuestions, Instant takenAt) {}
    public record ReviewView(Long id, Long studentId, Long courseId, int rating, String comment, Instant createdAt) {}
    public record SessionView(Long id, Long lessonId, Instant startsAt, Instant endsAt, String meetingUrl) {}

    public static UserView of(User e) { return new UserView(e.getId(), e.getName(), e.getEmail(), e.getRole()); }
    public static ProfileView of(Profile e) { return new ProfileView(e.getId(), e.getUser().getId(), e.getBio(), e.getAvatarUrl()); }
    public static NameView of(Category e) { return new NameView(e.getId(), e.getName()); }
    public static NameView of(Tag e) { return new NameView(e.getId(), e.getName()); }
    public static CourseView of(Course e) { return new CourseView(e.getId(), e.getTitle(), e.getDescription(), e.getTeacher().getId(), e.getCategory().getId()); }
    public static ModuleView of(Module e) { return new ModuleView(e.getId(), e.getCourse().getId(), e.getTitle(), e.getOrderIndex()); }
    public static LessonView of(Lesson e) { return new LessonView(e.getId(), e.getModule().getId(), e.getTitle(), e.getContent(), e.getVideoUrl(), e.getOrderIndex()); }
    public static EnrollmentView of(Enrollment e) { return new EnrollmentView(e.getId(), e.getStudent().getId(), e.getCourse().getId(), e.getEnrolledAt(), e.getStatus()); }
    public static AssignmentView of(Assignment e) { return new AssignmentView(e.getId(), e.getLesson().getId(), e.getTitle(), e.getDescription(), e.getDueDate(), e.getMaxScore()); }
    public static SubmissionView of(Submission e) { return new SubmissionView(e.getId(), e.getStudent().getId(), e.getAssignment().getId(), e.getContent(), e.getSubmittedAt(), e.getScore(), e.getFeedback(), e.getStatus()); }
    public static QuestionView of(Question e) { return of(e, e.getOrderIndex() == null ? 0 : e.getOrderIndex()); }
    public static QuestionView of(Question e, int fallbackOrder) { return new QuestionView(e.getId(), e.getText(), e.getOrderIndex() == null ? fallbackOrder : e.getOrderIndex(), e.getOptions().stream().map(Views::of).toList()); }
    public static OptionView of(AnswerOption e) { return new OptionView(e.getId(), e.getText()); }
    public static QuizView of(Quiz e) { return new QuizView(e.getId(), e.getModule().getId(), e.getTitle(), java.util.stream.IntStream.range(0, e.getQuestions().size()).mapToObj(i -> of(e.getQuestions().get(i), i)).toList()); }
    public static QuizResult of(QuizSubmission e) { return new QuizResult(e.getId(), e.getStudent().getId(), e.getQuiz().getId(), e.getScore(), e.getTotalQuestions(), e.getTakenAt()); }
    public static ReviewView of(CourseReview e) { return new ReviewView(e.getId(), e.getStudent().getId(), e.getCourse().getId(), e.getRating(), e.getComment(), e.getCreatedAt()); }
    public static SessionView of(LessonSession e) { return new SessionView(e.getId(), e.getLesson().getId(), e.getStartsAt(), e.getEndsAt(), e.getMeetingUrl()); }
}

