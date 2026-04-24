package com.vhs.quiz.controller;

import com.vhs.quiz.model.FinalResult;
import com.vhs.quiz.service.QuizService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/quiz")
public class QuizController {

    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    @GetMapping("/run")
    public ResponseEntity<FinalResult> runQuiz() {
        FinalResult result = quizService.runQuizFlow();
        return ResponseEntity.ok(result);
    }
}
