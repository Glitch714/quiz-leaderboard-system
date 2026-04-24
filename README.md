# Quiz Leaderboard System

## Overview
This is a production-level Spring Boot application built to participate in the Quiz Leaderboard task. It polls external API endpoints for quiz events over a specific number of intervals, aggregates the participants' scores after deduplicating identical events, and finally submits the generated leaderboard back to the central server.

## Approach
1. **Model & Separation of Concerns**: We follow a clean layered architecture, with `QuizController` providing the entry point, `QuizService` housing the core business logic, and simple POJO classes acting as data-transfer objects (DTOs) for robust JSON deserialization.
2. **Polling mechanism**: A loop iterating exactly 10 times requests new messages from the poll endpoint while maintaining a strict 5-second delay.
3. **Deduplication**: We utilize a `HashSet` using a composed string key `(roundId_participant)` ensuring exact duplication filtering.
4. **Aggregation**: A `HashMap` aggregates the scores corresponding to each unique participant.
5. **Sorting & Execution**: We use Java Stream API to effortlessly convert the aggregation map into a list of `LeaderboardEntry` objects, sorted by score in descending order and summing them to compute the total score.
6. **Exception Management & Resilience**: The `RestTemplate` implements a simple custom retry mechanism wrapper (up to 3 attempts with brief backoff delays) accommodating potential network flakiness.

## Prerequisites
- Java 17
- Maven 3.6+

## How to Run

1. Configure your registration number in `src/main/resources/application.properties`:
   ```properties
   api.reg-no=YOUR_REG_NO
   ```
2. Build the application using maven wrapper or a local maven installation:
   ```bash
   mvn clean install
   ```
3. Run the Spring Boot application:
   ```bash
   mvn spring-boot:run
   ```
4. Initiate the quiz workflow by sending a GET request to:
   ```
   http://localhost:8080/quiz/run
   ```
   *Note: This will block for at least 45 seconds due to the 5-second mandatory polling delays.*

## Sample Output

```json
{
  "leaderboard": [
    {
      "participant": "Alice",
      "totalScore": 100
    },
    {
      "participant": "Bob",
      "totalScore": 85
    }
  ],
  "total": 185
}
```
