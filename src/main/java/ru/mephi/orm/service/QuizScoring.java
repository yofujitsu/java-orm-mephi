package ru.mephi.orm.service;

import java.util.List;
import java.util.Map;
import java.util.HashSet;
import ru.mephi.orm.entity.AnswerOption;
import ru.mephi.orm.entity.Question;

final class QuizScoring {
    private QuizScoring() {}
    static int score(List<Question> questions, Map<Long, Long> answers) {
        var remaining = new HashSet<>(answers.keySet());
        int score = 0;
        for (Question question : questions) {
            Long selected = answers.get(question.getId());
            if (selected == null) continue;
            remaining.remove(question.getId());
            AnswerOption option = question.getOptions().stream().filter(o -> o.getId().equals(selected)).findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Option does not belong to the question"));
            if (option.isCorrect()) score++;
        }
        if (!remaining.isEmpty()) throw new IllegalArgumentException("Question does not belong to the quiz");
        return score;
    }
}
