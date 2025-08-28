package com.candeal.tools;

import org.springframework.stereotype.Component;

@Component
public class ScoreTrackerTool {

    private int userScore = 0;
    private int aiScore = 0;

    public void incrementUserScore() {
        userScore++;
    }

    public void incrementAiScore() {
        aiScore++;
    }

    public int getUserScore() {
        return userScore;
    }

    public int getAiScore() {
        return aiScore;
    }

    public void resetScores() {
        userScore = 0;
        aiScore = 0;
    }
}
