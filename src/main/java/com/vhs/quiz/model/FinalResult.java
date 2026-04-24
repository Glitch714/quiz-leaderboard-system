package com.vhs.quiz.model;

import java.util.List;

public class FinalResult {
    private List<LeaderboardEntry> leaderboard;
    private int total;

    public FinalResult(List<LeaderboardEntry> leaderboard, int total) {
        this.leaderboard = leaderboard;
        this.total = total;
    }

    public List<LeaderboardEntry> getLeaderboard() {
        return leaderboard;
    }
    public void setLeaderboard(List<LeaderboardEntry> leaderboard) {
        this.leaderboard = leaderboard;
    }

    public int getTotal() {
        return total;
    }
    public void setTotal(int total) {
        this.total = total;
    }
}
