package com.virtuehire.service;

import com.virtuehire.model.Question;
import com.virtuehire.repository.QuestionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class QuestionService {

    private final QuestionRepository questionRepository;

    @Value("${assessment.pass.percent}")
    private int passPercentage;

    public QuestionService(QuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    // Get questions for a specific level
    public List<Question> getQuestionsByLevel(int level) {
        return questionRepository.findByLevel(level);
    }

    // Evaluate answers and calculate score as percentage
    public Map<String, Object> evaluateWithScore(int level, Map<String, String> answers) {
        List<Question> questions = getQuestionsByLevel(level);
        int correctCount = 0;

        for (Question q : questions) {
            String userAnswer = answers.get("q" + q.getId());
            if (userAnswer != null && userAnswer.equalsIgnoreCase(q.getCorrectAnswer())) {
                correctCount++;
            }
        }

        int scorePercentage = 0;
        if (!questions.isEmpty()) {
            scorePercentage = (int) ((correctCount * 100.0) / questions.size());
        }

        boolean passed = scorePercentage >= passPercentage;

        Map<String, Object> result = new HashMap<>();
        result.put("score", scorePercentage);
        result.put("total", questions.size());
        result.put("passed", passed);

        return result;
    }
}
