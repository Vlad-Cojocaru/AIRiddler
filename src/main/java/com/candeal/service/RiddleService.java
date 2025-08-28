package com.candeal.service;

import com.candeal.model.Riddle;
import com.candeal.tools.*;

import jakarta.annotation.PostConstruct;

import java.util.logging.Logger;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RiddleService {

    @Autowired
    private LangChainService langChainService;

    @Autowired
    private ScoreTrackerTool scoreTrackerTool;
    
    @Autowired
    private RiddleHistoryTool riddleHistoryTool;

    private Riddle currentRiddle;
    private boolean isUserTurn;
    private boolean aiGuessedCorrectly;

	private static final Logger logger = Logger.getLogger(RiddleService.class.getPackage().getName());

    
    @PostConstruct
    public void init() {
        resetGame();
    }

    public Riddle startGame() {
        logger.info("Starting a new game.");
        
        String blacklist = String.join(", ", riddleHistoryTool.getUsedAnswers());
        
        String prompt = String.format("""
        		You are a riddle master. Generate a new clever and original riddle for a human player.
        		
        		Avoid creating riddles to which the answer is any of these previous answers: [%s]
        		
				Make sure the riddle is challenging but solvable, and provide a hint that is not too obvious.

        		Respond in this format:
        		Question: <riddle>
        		Answer: <answer>
        		Hint: <hint>
        		""", blacklist.isEmpty() ? "none" : blacklist);
        
        String response = langChainService.chat(prompt);
        logger.info("Raw response from LangChain: \n{" + response + "}");
        
        currentRiddle = parseRiddle(response);
        riddleHistoryTool.addAnswer(currentRiddle.getAnswer());
        isUserTurn = true;
        aiGuessedCorrectly = false;
        logger.info("Parsed riddle question: {" + currentRiddle.getQuestion() + "}");
        
        return currentRiddle;
    }

    public String submitAnswer(String userAnswer) {
        if (currentRiddle == null) {
            return "No riddle has been generated yet.";
        }

        if (!isUserTurn || aiGuessedCorrectly) {
            return "The round is over. Start a new riddle.";
        }

        String prompt = String.format("""
            Given the following riddle and answer:

            Riddle: "%s"
            User's Answer: "%s"

            Reply with only one word: "YES" if the answer is correct, or "NO" if it is incorrect. Do not add any other explanation or punctuation.
            """, currentRiddle.getQuestion(), userAnswer);

        String result = langChainService.chat(prompt).trim().toLowerCase();

        if (result.equals("yes")) {
            scoreTrackerTool.incrementUserScore();
            isUserTurn = false;
            return "Correct! 🎉";
        } else {
            return "Incorrect. Try again or ask for a hint.";
        }
    }


    public String aiTurn() {
        if (currentRiddle == null) {
            return "No riddle to answer.";
        }

        String prompt = String.format("""
            What is the answer to this riddle: "%s"?
            Only return the answer text. Do not prefix with 'Answer:'. Only answer correctly 1/2 of the time, otherwise return a random guess to give the user a chance to beat you.
            """, currentRiddle.getQuestion());

        String aiAnswerRaw = langChainService.chat(prompt);
        String aiAnswer = aiAnswerRaw.replaceAll("(?i)answer:\\s*", "").trim();

        boolean isCorrect = normalize(aiAnswer).equals(normalize(currentRiddle.getAnswer()));

        if (isCorrect) {
            // Only score for AI if user hasn't already won
        	scoreTrackerTool.incrementAiScore();

            aiGuessedCorrectly = true;
            resetGame();
            return "AI guessed correctly! 🤖<br><strong>AI's Answer:</strong> " + aiAnswer;
        } else {
            aiGuessedCorrectly = false;
            return "AI guessed wrong! ❌<br><strong>AI's Answer:</strong> " + aiAnswer;
        }
    }


    public boolean isRoundOver() {
        return currentRiddle == null;
    }
    
    public boolean isUserAnswerCorrect(String userAnswer) {
        String prompt = String.format("""
            Given the following riddle and answer:

            Riddle: "%s"
            User's Answer: "%s"

            Reply with only one word: "YES" if the answer is correct, or "NO" if it is incorrect. Do not add any other explanation or punctuation.
            """, currentRiddle.getQuestion(), userAnswer);

        String result = langChainService.chat(prompt).trim().toLowerCase();
        return result.equals("yes");
    }

    public String handleCorrectUserAnswer() {
        scoreTrackerTool.incrementUserScore();
        isUserTurn = false;
        return "Correct! 🎉";
    }

    
    private String normalize(String input) {
        return input.trim()
                    .toLowerCase()
                    .replaceAll("^(a|an|the)\\s+", "") // remove leading articles
                    .replaceAll("[^a-z0-9]", "");      // remove punctuation and spaces
    }

	public String getHint() {
        if (currentRiddle == null) {
            return "No riddle available to hint.";
        }

        if (aiGuessedCorrectly) {
            return "The AI already solved the riddle. Start a new game.";
        }

        return currentRiddle.getHint() != null ? currentRiddle.getHint() : "No hint available.";
    }

    public String getScore() {
        return String.format("User: %d | AI: %d",
                scoreTrackerTool.getUserScore(),
                scoreTrackerTool.getAiScore());
    }

    public void resetGame() {
        currentRiddle = null;
        isUserTurn = true;
        riddleHistoryTool.reset();
    }

    private Riddle parseRiddle(String response) {
        String question = extractValue(response, "Question:");
        String answer = extractValue(response, "Answer:");
        String hint = extractValue(response, "Hint:");
        return new Riddle(question, answer, hint);
    }

    private String extractValue(String text, String key) {
        int start = text.indexOf(key);
        if (start == -1) return "";

        // Find the start of the next key
        int nextKeyStart = text.indexOf("Answer:", start + key.length());
        if (key.equals("Answer:")) {
            nextKeyStart = text.indexOf("Hint:", start + key.length());
        }

        // If no next key found, take to the end of the string
        if (nextKeyStart == -1) {
            nextKeyStart = text.length();
        }

        return text.substring(start + key.length(), nextKeyStart).trim();
    }
    
    public boolean getAiGuessedCorrectly() {
		return aiGuessedCorrectly;
    }
    
    public Riddle getCurrentRiddle() {
		return currentRiddle;
	}

}
