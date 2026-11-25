package ru.mephi.orm.service;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import ru.mephi.orm.entity.AnswerOption;
import ru.mephi.orm.entity.Question;
import static org.assertj.core.api.Assertions.*;

class QuizScoringTest {
    private List<Question> questions() {
        Question question = new Question();
        ReflectionTestUtils.setField(question, "id", 10L);
        AnswerOption correct = new AnswerOption(); correct.setCorrect(true);
        ReflectionTestUtils.setField(correct, "id", 20L);
        AnswerOption wrong = new AnswerOption();
        ReflectionTestUtils.setField(wrong, "id", 21L);
        question.getOptions().addAll(List.of(correct, wrong));
        return List.of(question);
    }
    @Test void correctAnswerEarnsOnePoint() { assertThat(QuizScoring.score(questions(), Map.of(10L, 20L))).isEqualTo(1); }
    @Test void wrongAnswerEarnsZero() { assertThat(QuizScoring.score(questions(), Map.of(10L, 21L))).isZero(); }
    @Test void omittedAnswerEarnsZero() { assertThat(QuizScoring.score(questions(), Map.of())).isZero(); }
    @Test void foreignQuestionIsRejected() { assertThatIllegalArgumentException().isThrownBy(() -> QuizScoring.score(questions(), Map.of(11L, 20L))); }
    @Test void foreignOptionIsRejected() { assertThatIllegalArgumentException().isThrownBy(() -> QuizScoring.score(questions(), Map.of(10L, 22L))); }
}
