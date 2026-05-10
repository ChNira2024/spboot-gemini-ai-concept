package com.niranjana.search.summarize.service.impl;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.niranjana.search.summarize.dto.GeminiResponse;
import com.niranjana.search.summarize.dto.ResearchRequest;
import com.niranjana.search.summarize.exception.AIServiceException;
import com.niranjana.search.summarize.service.ResearchService;


@Service
public class ResearchServiceImpl implements ResearchService {
	
	private static final Logger log = LoggerFactory.getLogger(ResearchServiceImpl.class);

    @Value("${gemini.api.base-url}")
    private String geminiApiUrl;

    @Value("${gemini.api.key}")
    private String geminiApiKey;
    
    @Value("${gemini.api.model}")
    private String geminiApiModel;
    

    private final WebClient webClient;
    private final ObjectMapper objectMapper;

    public ResearchServiceImpl(WebClient webClient, ObjectMapper objectMapper) {
        this.webClient = webClient;
        this.objectMapper = objectMapper;
    }

    @Override
    public String processContent(ResearchRequest request) {

        if (request == null || request.getContent() == null || request.getContent().isBlank()) {
            throw new AIServiceException("Content cannot be empty");
        }
        log.info("Processing request with operation: {}", request.getOperation());

        String prompt = buildPrompt(request);
        
        String url = geminiApiUrl + "/" + geminiApiModel + ":generateContent";

        Map<String, Object> requestBody = Map.of(
                "contents", new Object[]{
                        Map.of("parts", new Object[]{
                                Map.of("text", prompt)
                        })
                }
        );

        try {
            String response = webClient.post()
                    .uri(url)
                    .header("x-goog-api-key", geminiApiKey)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(java.time.Duration.ofSeconds(10))//“Wait maximum 10 seconds for Gemini API response. If not received → throw error.”
                    .block();

            if (response == null || response.isBlank()) {
                throw new AIServiceException("Empty response from AI service");
            }

            log.debug("Received response from Gemini API, length: {}", response.length());
            log.debug("Full RAW Response {}", response);

            String parsedResponse = extractTextFromResponse(response);  
            
            log.info("parsedResponse is:  {}", parsedResponse);
            log.info("Response generated successfully");
            return parsedResponse;
            
        } catch (Exception e) {
            log.error("Error while calling Gemini API", e);
            throw new AIServiceException("Failed to process AI request", e);
        }
    }

    private String extractTextFromResponse(String response) {
        try {
            GeminiResponse geminiResponse = objectMapper.readValue(response, GeminiResponse.class);

            if (geminiResponse.getCandidates() == null || geminiResponse.getCandidates().isEmpty()) {
                throw new AIServiceException("No candidates found in AI response");
            }

            GeminiResponse.Candidate candidate = geminiResponse.getCandidates().get(0);

            if (candidate.getContent() == null || candidate.getContent().getParts() == null || candidate.getContent().getParts().isEmpty()) {
                throw new AIServiceException("No content parts found in AI response");
            }

            return candidate.getContent().getParts().get(0).getText();

        } catch (Exception e) {
            log.error("Parsing error", e);
            throw new AIServiceException("Error parsing AI response", e);
        }
    }

    private String buildPrompt(ResearchRequest request) {
        switch (request.getOperation()) {
            case "summarize":
                return "Provide a concise summary:\n\n" + request.getContent();
            case "suggest":
                return "Suggest related topics with bullet points:\n\n" + request.getContent();
            default:
                throw new AIServiceException("Invalid operation");
        }
    }
}