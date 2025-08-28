package com.candeal.tools;

import java.util.HashSet;
import java.util.Set;
import java.util.logging.Logger;

import org.springframework.stereotype.Component;

import com.candeal.controller.RiddleController;

@Component
public class RiddleHistoryTool {

	private static final Logger logger = Logger.getLogger(RiddleController.class.getPackage().getName());
	
    private final Set<String> usedAnswers = new HashSet<>();

    public void addAnswer(String answer) {
        usedAnswers.add(normalize(answer));
    }

    public boolean isUsed(String answer) {
        return usedAnswers.contains(normalize(answer));
    }

    public Set<String> getUsedAnswers() {
    	logger.info("Retrieving used answers: " + usedAnswers);
        return Set.copyOf(usedAnswers);
    }

    public void reset() {
        usedAnswers.clear();
    }

    private String normalize(String input) {
        return input.trim()
                    .toLowerCase()
                    .replaceAll("^(a|an|the)\\s+", "")
                    .replaceAll("[^a-z0-9]", "");
    }
}
