package com.candeal.config;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import dev.langchain4j.model.azure.AzureOpenAiChatModel;

@Configuration
public class LangChainConfig {

	@Value("${azure.openai.api.key}")
	private String apiKey;
	
	@Value("${azure.openai.endpoint}")
	private String endpoint;
	
	@Value("${azure.openai.deployment.name}")
	private String deploymentName;
	
	@Value("${azure.openai.temperature:0.8}")
	private double temperature;

	@Value("${azure.openai.maxRetries:3}")
	private int maxRetries;

	@Bean
	public AzureOpenAiChatModel chatModel() {
		return AzureOpenAiChatModel.builder()
			.apiKey(apiKey)
			.endpoint(endpoint)
			.timeout(Duration.ofMinutes(5))
            .maxRetries(maxRetries)
			.deploymentName(deploymentName)
			.build();
	}

}
