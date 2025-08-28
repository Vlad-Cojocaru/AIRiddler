package com.candeal.service;

import dev.langchain4j.data.message.*;
import dev.langchain4j.model.azure.AzureOpenAiChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.request.ChatRequestParameters;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

import static dev.langchain4j.data.message.UserMessage.userMessage;

@Service
public class LangChainService {

    @Autowired
    private AzureOpenAiChatModel azureOpenAiModel;

    private List<ChatMessage> chatHistory;

    @PostConstruct
    public void init() {
        chatHistory = new ArrayList<>();
    }

    public String chat(String userInput) {
        try {
            UserMessage userMessage = userMessage(userInput);
            chatHistory.add(userMessage);

            ChatRequest chatRequest = ChatRequest.builder()
                    .messages(chatHistory)
                    .parameters(ChatRequestParameters.builder().build())
                    .build();

            AiMessage aiMessage = azureOpenAiModel.chat(chatRequest).aiMessage();
            chatHistory.add(aiMessage);
            return aiMessage.text();

        } catch (Exception e) {
            return "Error during chat: " + e.getMessage();
        }
    }
}
