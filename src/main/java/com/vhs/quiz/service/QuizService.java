package com.vhs.quiz.service;

import com.vhs.quiz.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class QuizService {

    private static final Logger logger = LoggerFactory.getLogger(QuizService.class);
    
    @Value("${api.base-url:https://devapigw.vidalhealthtpa.com/srm-quiz-task}")
    private String baseUrl;

    @Value("${api.reg-no:YOUR_REG_NO}")
    private String regNo;

    private final RestTemplate restTemplate;

    public QuizService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public FinalResult runQuizFlow() {
        Set<String> uniqueEvents = new HashSet<>();
        Map<String, Integer> scoreAggregation = new HashMap<>();

        for (int poll = 0; poll < 10; poll++) {
            logger.info("Polling API for poll index: {}", poll);
            ApiResponse response = fetchWithRetry(poll, 3);
            
            if (response != null && response.getEvents() != null) {
                for (Event event : response.getEvents()) {
                    String uniqueKey = event.getRoundId() + "_" + event.getParticipant();
                    if (uniqueEvents.add(uniqueKey)) {
                        scoreAggregation.put(event.getParticipant(),
                                scoreAggregation.getOrDefault(event.getParticipant(), 0) + event.getScore());
                    } else {
                        logger.debug("Duplicate event ignored: {}", uniqueKey);
                    }
                }
            } else {
                logger.warn("Received empty response or events for poll: {}", poll);
            }

            if (poll < 9) {
                logger.info("Waiting 5 seconds before next poll...");
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    logger.error("Thread sleep interrupted", e);
                }
            }
        }

        List<LeaderboardEntry> leaderboard = scoreAggregation.entrySet().stream()
                .map(entry -> new LeaderboardEntry(entry.getKey(), entry.getValue()))
                .sorted((a, b) -> Integer.compare(b.getTotalScore(), a.getTotalScore()))
                .collect(Collectors.toList());

        int totalSum = leaderboard.stream().mapToInt(LeaderboardEntry::getTotalScore).sum();

        logger.info("Submitting final leaderboard to API...");
        submitResult(leaderboard);

        return new FinalResult(leaderboard, totalSum);
    }

    private ApiResponse fetchWithRetry(int poll, int maxRetries) {
        String url = String.format("%s/quiz/messages?regNo=%s&poll=%d", baseUrl, regNo, poll);
        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                ResponseEntity<ApiResponse> response = restTemplate.getForEntity(url, ApiResponse.class);
                return response.getBody();
            } catch (RestClientException e) {
                logger.error("API call failed for poll {}. Attempt {} / {}", poll, attempt, maxRetries, e);
                if (attempt == maxRetries) {
                    logger.error("Max retries reached for poll {}", poll);
                    return null;
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
        return null;
    }

    private void submitResult(List<LeaderboardEntry> leaderboard) {
        String submitUrl = baseUrl + "/quiz/submit";
        SubmitRequest request = new SubmitRequest(regNo, leaderboard);
        
        try {
            ResponseEntity<String> response = restTemplate.postForEntity(submitUrl, request, String.class);
            logger.info("Submit API Response Code: {}", response.getStatusCode());
            logger.info("Submit API Response Body: {}", response.getBody());
        } catch (RestClientException e) {
            logger.error("Failed to submit results to API", e);
        }
    }
}
