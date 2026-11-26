package ru.mephi.orm.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import ru.mephi.orm.entity.Role;

public final class Requests {
    private Requests() {}
    public record UserInput(@NotBlank @Size(max = 255) String name, @NotBlank @Email @Size(max = 255) String email, @NotNull Role role) {}
    public record ProfileInput(@Size(max = 4000) String bio, @Size(max = 255) String avatarUrl) {}
    public record NameInput(@NotBlank @Size(max = 255) String name) {}
    public record CourseInput(@NotBlank @Size(max = 255) String title, @Size(max = 10000) String description,
            @NotNull @Positive Long teacherId, @NotNull @Positive Long categoryId, @NotNull Set<@NotNull @Positive Long> tagIds) {}
    public record ModuleInput(@NotNull @Positive Long teacherId, @NotBlank @Size(max = 255) String title, @Min(0) int orderIndex) {}
    public record LessonInput(@NotNull @Positive Long teacherId, @NotBlank @Size(max = 255) String title,
            @Size(max = 20000) String content, @Size(max = 255) String videoUrl, @Min(0) int orderIndex) {}
    public record EnrollmentInput(@NotNull @Positive Long studentId) {}
    public record AssignmentInput(@NotNull @Positive Long teacherId, @NotBlank @Size(max = 255) String title,
            @NotBlank @Size(max = 10000) String description, @NotNull Instant dueDate, @Positive int maxScore) {}
    public record SubmissionInput(@NotNull @Positive Long studentId, @NotBlank @Size(max = 20000) String content) {}
    public record GradeInput(@NotNull @Positive Long teacherId, @NotNull @Min(0) Integer score, @Size(max = 4000) String feedback) {}
    public record OptionInput(@NotBlank @Size(max = 4000) String text, boolean correct) {}
    public record QuestionInput(@NotBlank @Size(max = 4000) String text, @NotNull @Size(min = 2, max = 20) List<@NotNull @Valid OptionInput> options) {}
    public record QuizInput(@NotNull @Positive Long teacherId, @NotBlank @Size(max = 255) String title,
            @NotNull @Size(min = 1, max = 100) List<@NotNull @Valid QuestionInput> questions) {}
    public record QuizAnswers(@NotNull @Positive Long studentId, @NotNull @Size(max = 100) Map<@NotNull @Positive Long, @NotNull @Positive Long> answers) {}
    public record ReviewInput(@NotNull @Positive Long studentId, @Min(1) @Max(5) int rating, @Size(max = 4000) String comment) {}
    public record SessionInput(@NotNull @Positive Long teacherId, @NotNull Instant startsAt, @NotNull Instant endsAt, @Size(max = 255) String meetingUrl) {}
}

