package com.candeal.controller;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.candeal.model.Riddle;
import com.candeal.service.RiddleService;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*") // Allow frontend access
public class RiddleController {

    @Autowired
    private RiddleService riddleService;

	private static final Logger logger = Logger.getLogger(RiddleController.class.getPackage().getName());
    
    @PostMapping("/start")
    public Riddle startGame() {
    	logger.info("Received request: /api/start");
        Riddle riddle = riddleService.startGame();
        logger.info("Generated riddle question: " + riddle.getQuestion());
        logger.info("Returning Riddle: " + riddle);
        return riddle;
    }
    

    @PostMapping("/answer")
    public Map<String, String> submitAnswer(@RequestParam String userAnswer) {
        Map<String, String> result = new HashMap<>();

        boolean userCorrect = riddleService.isUserAnswerCorrect(userAnswer);
        
        String aiResult = riddleService.aiTurn(); // AI always guesses
        
        String userResult;
        if (userCorrect) {
        	userResult = riddleService.handleCorrectUserAnswer();
		} else {
			if (riddleService.getAiGuessedCorrectly()) {
				userResult = "Incorrect!";
			} else {
				userResult = "Incorrect. Try again or ask for a hint.";
			}
		}
        
        result.put("userResult", userResult);
        result.put("aiResult", aiResult);

        result.put("score", riddleService.getScore());
        result.put("roundOver", String.valueOf(riddleService.isRoundOver()));

        return result;
    }



    @GetMapping("/hint")
    public String getHint() {
    	if (riddleService.getCurrentRiddle() == null) {
			return "No riddle has been generated yet.";
		}
        return riddleService.getHint();
    }

    @GetMapping("/score")
    public String getScore() {
        return riddleService.getScore();
    }

    @PostMapping("/reset")
    public String resetGame() {
        riddleService.resetGame();
        return "Game has been reset.";
    }
}
