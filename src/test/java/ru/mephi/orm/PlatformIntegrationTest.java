package ru.mephi.orm;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class PlatformIntegrationTest extends ApplicationContextTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired JdbcTemplate jdbc;
    @Autowired jakarta.persistence.EntityManager entityManager;
    @Autowired jakarta.persistence.EntityManagerFactory entityManagerFactory;
    @Autowired org.springframework.transaction.PlatformTransactionManager transactions;
    @Autowired ru.mephi.orm.service.CourseService courseService;

    @Test void swaggerUiAndOpenApiSpecificationAreAvailable() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.paths['/api/courses']").exists());
        mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
    }

    JsonNode request(MockHttpServletRequestBuilder request, Object body, int expected) throws Exception {
        if (body != null) request.contentType("application/json").content(json.writeValueAsBytes(body));
        String response = mvc.perform(request).andExpect(status().is(expected)).andReturn().getResponse().getContentAsString();
        return response.isEmpty() ? json.nullNode() : json.readTree(response);
    }

    long user(String role) throws Exception {
        return request(post("/api/users"), Map.of("name", "Test", "email", UUID.randomUUID() + "@example.org", "role", role), 201).path("id").asLong();
    }

    Fixture fixture() throws Exception {
        long teacher = user("TEACHER"), student = user("STUDENT");
        long category = request(post("/api/categories"), Map.of("name", UUID.randomUUID().toString()), 201).path("id").asLong();
        long tag = request(post("/api/tags"), Map.of("name", UUID.randomUUID().toString()), 201).path("id").asLong();
        long course = request(post("/api/courses"), Map.of("title", "Hibernate", "description", "ORM", "teacherId", teacher, "categoryId", category, "tagIds", List.of(tag)), 201).path("id").asLong();
        long module = request(post("/api/courses/{id}/modules", course), Map.of("teacherId", teacher, "title", "JPA", "orderIndex", 0), 201).path("id").asLong();
        long lesson = request(post("/api/modules/{id}/lessons", module), Map.of("teacherId", teacher, "title", "Entities", "content", "Read the lesson", "orderIndex", 0), 201).path("id").asLong();
        return new Fixture(teacher, student, category, tag, course, module, lesson);
    }

    long assignment(Fixture f, String deadline) throws Exception {
        return request(post("/api/lessons/{id}/assignments", f.lesson), Map.of("teacherId", f.teacher, "title", "Map entities", "description", "Create relations", "dueDate", deadline, "maxScore", 10), 201).path("id").asLong();
    }

    void enroll(Fixture f) throws Exception {
        request(post("/api/courses/{id}/enrollments", f.course), Map.of("studentId", f.student), 201);
    }

    @Test void courseStructureCanBeReadAndUpdated() throws Exception {
        Fixture f = fixture();
        JsonNode course = request(get("/api/courses/{id}", f.course), null, 200);
        assertThat(course.path("modules").get(0).path("lessons").get(0).path("title").asText()).isEqualTo("Entities");
        request(put("/api/courses/{id}", f.course).param("teacherId", "" + f.teacher), Map.of("title", "Updated", "description", "New", "teacherId", f.teacher, "categoryId", f.category, "tagIds", List.of(f.tag)), 200);
        assertThat(request(get("/api/courses/{id}", f.course), null, 200).path("title").asText()).isEqualTo("Updated");
    }

    @Test void duplicateEmailIsConflict() throws Exception {
        var body = Map.of("name", "Student", "email", UUID.randomUUID() + "@example.org", "role", "STUDENT");
        request(post("/api/users"), body, 201);
        request(post("/api/users"), body, 409);
    }

    @Test void validatesInputAndMissingObjects() throws Exception {
        request(post("/api/users"), Map.of("name", "", "email", "bad", "role", "STUDENT"), 400);
        request(get("/api/courses/9223372036854775807"), null, 404);
        request(get("/api/courses").param("size", "10000"), null, 400);
    }

    @Test void profileCrudWorks() throws Exception {
        long id = user("STUDENT");
        request(put("/api/users/{id}/profile", id), Map.of("bio", "Java", "avatarUrl", "https://example.org/avatar.png"), 200);
        assertThat(request(get("/api/users/{id}/profile", id), null, 200).path("bio").asText()).isEqualTo("Java");
        request(delete("/api/users/{id}/profile", id), null, 204);
        request(get("/api/users/{id}/profile", id), null, 404);
    }

    @Test void enrollmentListsAndUnsubscribeWork() throws Exception {
        Fixture f = fixture(); enroll(f);
        assertThat(request(get("/api/courses/{id}/students", f.course), null, 200).path("content").get(0).path("id").asLong()).isEqualTo(f.student);
        assertThat(request(get("/api/users/{id}/courses", f.student), null, 200).path("content").get(0).path("id").asLong()).isEqualTo(f.course);
        request(post("/api/courses/{id}/enrollments", f.course), Map.of("studentId", f.student), 409);
        request(delete("/api/courses/{id}/enrollments/{student}", f.course, f.student), null, 204);
        assertThat(request(get("/api/users/{id}/courses", f.student), null, 200).path("totalElements").asLong()).isZero();
    }

    @Test void onlyStudentCanEnroll() throws Exception {
        Fixture f = fixture();
        request(post("/api/courses/{id}/enrollments", f.course), Map.of("studentId", f.teacher), 403);
    }

    @Test void submissionRequiresEnrollment() throws Exception {
        Fixture f = fixture(); long a = assignment(f, "2099-01-01T00:00:00Z");
        request(post("/api/assignments/{id}/submissions", a), Map.of("studentId", f.student, "content", "Solution"), 403);
    }

    @Test void submissionIsUniqueAndCanBeGraded() throws Exception {
        Fixture f = fixture(); enroll(f); long a = assignment(f, "2099-01-01T00:00:00Z");
        var body = Map.of("studentId", f.student, "content", "Solution");
        long s = request(post("/api/assignments/{id}/submissions", a), body, 201).path("id").asLong();
        request(post("/api/assignments/{id}/submissions", a), body, 409);
        request(patch("/api/submissions/{id}/grade", s), Map.of("teacherId", f.teacher, "score", 8, "feedback", "Good"), 200);
        JsonNode result = request(get("/api/users/{id}/submissions", f.student), null, 200).path("content").get(0);
        assertThat(result.path("score").asInt()).isEqualTo(8);
        assertThat(result.path("status").asText()).isEqualTo("GRADED");
        request(delete("/api/courses/{id}/enrollments/{student}", f.course, f.student), null, 204);
        assertThat(request(get("/api/users/{id}/submissions", f.student), null, 200).path("totalElements").asLong()).isEqualTo(1);
        request(delete("/api/courses/{id}", f.course).param("teacherId", "" + f.teacher), null, 409);
    }

    @Test void gradingRejectsWrongTeacherAndOutOfRangeScore() throws Exception {
        Fixture f = fixture(); enroll(f); long a = assignment(f, "2099-01-01T00:00:00Z");
        long s = request(post("/api/assignments/{id}/submissions", a), Map.of("studentId", f.student, "content", "Solution"), 201).path("id").asLong();
        request(patch("/api/submissions/{id}/grade", s), Map.of("teacherId", user("TEACHER"), "score", 5), 403);
        request(patch("/api/submissions/{id}/grade", s), Map.of("teacherId", f.teacher, "score", 11), 400);
    }

    @Test void expiredAssignmentRejectsSubmission() throws Exception {
        Fixture f = fixture(); enroll(f); long a = assignment(f, "2000-01-01T00:00:00Z");
        request(post("/api/assignments/{id}/submissions", a), Map.of("studentId", f.student, "content", "Late"), 400);
    }

    @Test void cannotDeleteCourseWithEnrollment() throws Exception {
        Fixture f = fixture(); enroll(f);
        request(delete("/api/courses/{id}", f.course).param("teacherId", "" + f.teacher), null, 409);
        request(get("/api/lessons/{id}", f.lesson), null, 200);
    }

    @Test void deletingEmptyCoursePreservesSharedEntities() throws Exception {
        Fixture f = fixture();
        request(delete("/api/courses/{id}", f.course).param("teacherId", "" + f.teacher), null, 204);
        request(get("/api/lessons/{id}", f.lesson), null, 404);
        request(get("/api/users/{id}", f.teacher), null, 200);
        request(get("/api/categories/{id}", f.category), null, 200);
        request(get("/api/tags/{id}", f.tag), null, 200);
    }

    @Test void moduleOrderMustBeUnique() throws Exception {
        Fixture f = fixture();
        request(post("/api/courses/{id}/modules", f.course), Map.of("teacherId", f.teacher, "title", "Duplicate", "orderIndex", 0), 409);
    }

    @Test void quizScoresAnswersAndDoesNotExposeCorrectness() throws Exception {
        Fixture f = fixture(); enroll(f);
        JsonNode quiz = request(post("/api/modules/{id}/quiz", f.module), quizBody(f.teacher), 201);
        assertThat(quiz.toString()).doesNotContain("correct", "isCorrect");
        long q = quiz.path("questions").get(0).path("id").asLong();
        long option = quiz.path("questions").get(0).path("options").get(0).path("id").asLong();
        long id = quiz.path("id").asLong();
        JsonNode result = request(post("/api/quizzes/{id}/submissions", id), Map.of("studentId", f.student, "answers", Map.of("" + q, option)), 201);
        assertThat(result.path("score").asInt()).isEqualTo(1);
        assertThat(result.path("totalQuestions").asInt()).isEqualTo(1);
        request(post("/api/quizzes/{id}/submissions", id), Map.of("studentId", f.student, "answers", Map.of("99999999", option)), 400);
        request(post("/api/quizzes/{id}/submissions", id), Map.of("studentId", f.student, "answers", Map.of("" + q, 99999999)), 400);
        assertThat(request(get("/api/users/{id}/quiz-results", f.student), null, 200).path("totalElements").asLong()).isEqualTo(1);
        request(delete("/api/quizzes/{id}", id).param("teacherId", "" + f.teacher), null, 409);
    }

    @Test void questionCrudPreservesSiblingQuestionIdsAndOptionsArePaged() throws Exception {
        Fixture f = fixture();
        long quiz = request(post("/api/modules/{id}/quiz", f.module), quizBody(f.teacher), 201).path("id").asLong();
        long original = request(get("/api/quizzes/{id}/questions", quiz), null, 200).path("content").get(0).path("id").asLong();
        long added = request(post("/api/quizzes/{id}/questions", quiz).param("teacherId", "" + f.teacher),
                Map.of("text", "Second question", "options", List.of(Map.of("text", "Yes", "correct", true), Map.of("text", "No", "correct", false))), 201).path("id").asLong();
        assertThat(request(get("/api/questions/{id}/options", added), null, 200).path("totalElements").asLong()).isEqualTo(2);
        request(put("/api/questions/{id}", added).param("teacherId", "" + f.teacher),
                Map.of("text", "Updated second", "options", List.of(Map.of("text", "Yes", "correct", true), Map.of("text", "No", "correct", false))), 200);
        assertThat(request(get("/api/quizzes/{id}/questions", quiz), null, 200).path("content").get(0).path("id").asLong()).isEqualTo(original);
        request(delete("/api/questions/{id}", added).param("teacherId", "" + f.teacher), null, 204);
        assertThat(request(get("/api/quizzes/{id}/questions", quiz), null, 200).path("content").get(0).path("id").asLong()).isEqualTo(original);
    }

    @Test void questionEditsAreRejectedAfterQuizResult() throws Exception {
        Fixture f = fixture(); enroll(f);
        JsonNode quiz = request(post("/api/modules/{id}/quiz", f.module), quizBody(f.teacher), 201);
        long question = quiz.path("questions").get(0).path("id").asLong();
        request(post("/api/quizzes/{id}/submissions", quiz.path("id").asLong()), Map.of("studentId", f.student, "answers", Map.of()), 201);
        request(put("/api/questions/{id}", question).param("teacherId", "" + f.teacher),
                Map.of("text", "Changed", "options", List.of(Map.of("text", "Yes", "correct", true), Map.of("text", "No", "correct", false))), 409);
    }

    @Test void legacyQuestionOrderUsesStableIds() throws Exception {
        Fixture f = fixture();
        var inputs = java.util.stream.IntStream.range(0, 3).mapToObj(i -> Map.<String, Object>of("text", "Q" + i, "options",
                List.of(Map.of("text", "Correct", "correct", true), Map.of("text", "Wrong", "correct", false)))).toList();
        long quiz = request(post("/api/modules/{id}/quiz", f.module), Map.of("teacherId", f.teacher, "title", "Legacy", "questions", inputs), 201).path("id").asLong();
        jdbc.update("update questions set order_index = null where quiz_id = ?", quiz);
        var questions = request(get("/api/quizzes/{id}", quiz), null, 200).path("questions");
        assertThat(questions.get(0).path("orderIndex").asInt()).isZero();
        assertThat(questions.get(1).path("orderIndex").asInt()).isEqualTo(1);
        assertThat(questions.get(2).path("orderIndex").asInt()).isEqualTo(2);
    }

    @Test void moduleAndLessonListsArePaged() throws Exception {
        Fixture f = fixture();
        assertThat(request(get("/api/courses/{id}/modules", f.course), null, 200).path("totalElements").asLong()).isEqualTo(1);
        assertThat(request(get("/api/modules/{id}/lessons", f.module), null, 200).path("totalElements").asLong()).isEqualTo(1);
    }

    Map<String, Object> quizBody(long teacher) {
        return Map.of("teacherId", teacher, "title", "JPA quiz", "questions", List.of(Map.of("text", "ORM?", "options", List.of(Map.of("text", "Mapping", "correct", true), Map.of("text", "Network", "correct", false)))));
    }

    @Test void invalidQuizRollsBack() throws Exception {
        Fixture f = fixture();
        long before = jdbc.queryForObject("select count(*) from quizzes", Long.class);
        request(post("/api/modules/{id}/quiz", f.module), Map.of("teacherId", f.teacher, "title", "Invalid", "questions", List.of(Map.of("text", "Bad", "options", List.of(Map.of("text", "No", "correct", false), Map.of("text", "No2", "correct", false))))), 400);
        assertThat(jdbc.queryForObject("select count(*) from quizzes", Long.class)).isEqualTo(before);
    }

    @Test void reviewsAndScheduleValidateBoundaries() throws Exception {
        Fixture f = fixture(); enroll(f);
        request(post("/api/courses/{id}/reviews", f.course), Map.of("studentId", f.student, "rating", 6, "comment", "bad"), 400);
        long review = request(post("/api/courses/{id}/reviews", f.course), Map.of("studentId", f.student, "rating", 5, "comment", "Great"), 201).path("id").asLong();
        request(delete("/api/reviews/{id}", review).param("studentId", "" + f.student), null, 204);
        request(post("/api/lessons/{id}/sessions", f.lesson), Map.of("teacherId", f.teacher, "startsAt", "2030-01-01T12:00:00Z", "endsAt", "2030-01-01T11:00:00Z"), 400);
        long session = request(post("/api/lessons/{id}/sessions", f.lesson), Map.of("teacherId", f.teacher, "startsAt", "2030-01-01T12:00:00Z", "endsAt", "2030-01-01T13:00:00Z"), 201).path("id").asLong();
        request(delete("/api/sessions/{id}", session).param("teacherId", "" + f.teacher), null, 204);
    }

    @Test void databasePreventsDuplicateEnrollment() throws Exception {
        Fixture f = fixture(); enroll(f);
        org.junit.jupiter.api.Assertions.assertThrows(org.springframework.dao.DataIntegrityViolationException.class,
                () -> jdbc.update("insert into enrollments(student_id, course_id, enrolled_at, status) values (?, ?, now(), 'ACTIVE')", f.student, f.course));
    }

    @Test void modelContainsRequiredRelationshipsAndLazyLoadingWorks() throws Exception {
        assertThat(entityManagerFactory.getMetamodel().getEntities()).hasSize(16);
        Fixture f = fixture();
        var transaction = new org.springframework.transaction.support.TransactionTemplate(transactions);
        ru.mephi.orm.entity.Course detached = transaction.execute(status -> entityManager.find(ru.mephi.orm.entity.Course.class, f.course));
        org.junit.jupiter.api.Assertions.assertThrows(org.hibernate.LazyInitializationException.class, () -> detached.getModules().size());
        assertThat(courseService.get(f.course).modules().get(0).lessons()).hasSize(1);
    }

    @Test void courseListingHasBoundedQueryCount() throws Exception {
        fixture(); fixture(); fixture();
        var statistics = entityManagerFactory.unwrap(org.hibernate.SessionFactory.class).getStatistics();
        statistics.clear();
        assertThat(courseService.list(org.springframework.data.domain.PageRequest.of(0, 100)).content()).hasSizeGreaterThanOrEqualTo(3);
        assertThat(statistics.getPrepareStatementCount()).isLessThanOrEqualTo(3);
    }

    @Test void readingQuizLoadsOptionsWithoutOneQueryPerQuestion() throws Exception {
        Fixture f = fixture();
        List<Map<String, Object>> questions = java.util.stream.IntStream.range(0, 20).mapToObj(i ->
                Map.<String, Object>of("text", "Question " + i, "options", List.of(
                        Map.of("text", "Correct", "correct", true), Map.of("text", "Wrong", "correct", false)))).toList();
        long quiz = request(post("/api/modules/{id}/quiz", f.module), Map.of("teacherId", f.teacher, "title", "Quiz", "questions", questions), 201).path("id").asLong();
        var statistics = entityManagerFactory.unwrap(org.hibernate.SessionFactory.class).getStatistics();
        statistics.clear();
        assertThat(request(get("/api/quizzes/{id}", quiz), null, 200).path("questions")).hasSize(20);
        assertThat(statistics.getPrepareStatementCount()).isLessThanOrEqualTo(4);
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.CsvSource({"2026-11-25T12:00:01Z,201", "2026-11-25T12:00:00Z,201", "2026-11-25T11:59:59Z,400"})
    void deadlineBoundary(String deadline, int status) throws Exception {
        Fixture f = fixture(); enroll(f); long a = assignment(f, deadline);
        request(post("/api/assignments/{id}/submissions", a), Map.of("studentId", f.student, "content", "Solution"), status);
    }

    @Test void partialCourseCreationRollsBack() throws Exception {
        Fixture f = fixture();
        long before = jdbc.queryForObject("select count(*) from courses", Long.class);
        request(post("/api/courses"), Map.of("title", "Rollback", "teacherId", f.teacher, "categoryId", f.category, "tagIds", List.of(f.tag, Long.MAX_VALUE)), 404);
        assertThat(jdbc.queryForObject("select count(*) from courses", Long.class)).isEqualTo(before);
    }

    @Test void mutableResourcesSupportUpdateAndDelete() throws Exception {
        Fixture f = fixture();
        request(put("/api/users/{id}", f.student), Map.of("name", "Renamed", "email", UUID.randomUUID() + "@example.org", "role", "STUDENT"), 200);
        request(put("/api/categories/{id}", f.category), Map.of("name", UUID.randomUUID().toString()), 200);
        request(put("/api/tags/{id}", f.tag), Map.of("name", UUID.randomUUID().toString()), 200);
        request(put("/api/modules/{id}", f.module), Map.of("teacherId", f.teacher, "title", "Updated module", "orderIndex", 2), 200);
        request(put("/api/lessons/{id}", f.lesson), Map.of("teacherId", f.teacher, "title", "Updated lesson", "orderIndex", 3), 200);
        long a = assignment(f, "2099-01-01T00:00:00Z");
        request(put("/api/assignments/{id}", a), Map.of("teacherId", f.teacher, "title", "Updated assignment", "description", "New", "dueDate", "2099-01-01T00:00:00Z", "maxScore", 20), 200);
        assertThat(request(get("/api/assignments/{id}", a), null, 200).path("maxScore").asInt()).isEqualTo(20);
        long q = request(post("/api/modules/{id}/quiz", f.module), quizBody(f.teacher), 201).path("id").asLong();
        request(put("/api/quizzes/{id}", q), quizBody(f.teacher), 200);
        request(delete("/api/quizzes/{id}", q).param("teacherId", "" + f.teacher), null, 204);
        request(delete("/api/assignments/{id}", a).param("teacherId", "" + f.teacher), null, 204);
        request(delete("/api/lessons/{id}", f.lesson).param("teacherId", "" + f.teacher), null, 204);
        request(delete("/api/modules/{id}", f.module).param("teacherId", "" + f.teacher), null, 204);
        request(delete("/api/courses/{id}", f.course).param("teacherId", "" + f.teacher), null, 204);
        request(delete("/api/categories/{id}", f.category), null, 204);
        request(delete("/api/tags/{id}", f.tag), null, 204);
        request(delete("/api/users/{id}", f.student), null, 204);
    }

    record Fixture(long teacher, long student, long category, long tag, long course, long module, long lesson) {}
}
