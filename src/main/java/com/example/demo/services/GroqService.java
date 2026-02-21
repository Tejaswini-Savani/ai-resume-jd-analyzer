package com.example.demo.services;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class GroqService {

    @Value("${groq.api.key}")
    private String apiKey;

    @Value("${groq.api.url}")
    private String apiUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    public String analyzeResume(String resumeText) {

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", "llama-3.1-8b-instant");

        List<Map<String, String>> messages = new ArrayList<>();

        messages.add(Map.of(
                "role", "system",
                "content", "You are an ATS Resume Analyzer. Always return valid JSON only."
        ));

        messages.add(Map.of(
                "role", "user",
                "content", """
                        Analyze the following resume and return JSON:
                        {
                          extracted_skills: [],
                          experience_summary: "",
                          strengths: [],
                          improvement_suggestions: []
                        }

                        Resume:
                        %s
                        """.formatted(resumeText)
        ));

        requestBody.put("messages", messages);
        requestBody.put("temperature", 0.2);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        ResponseEntity<String> response = restTemplate.postForEntity(apiUrl, entity, String.class);

        return response.getBody();
    }
    
    public String matchResumeWithJD(String resumeText, String jobDescription) {

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", "llama-3.1-8b-instant");

        List<Map<String, String>> messages = new ArrayList<>();

        messages.add(Map.of(
                "role", "system",
                "content", "You are an ATS Resume Analyzer. Always return valid JSON only."
        ));

        messages.add(Map.of(
                "role", "user",
                "content", """
                        Compare the resume and job description below.

                        Return JSON:
                        {
                          match_percentage: number,
                          matching_skills: [],
                          missing_skills: [],
                          improvement_suggestions: []
                        }

                        Resume:
                        %s

                        Job Description:
                        %s
                        """.formatted(resumeText, jobDescription)
        ));

        requestBody.put("messages", messages);
        requestBody.put("temperature", 0.2);

        HttpEntity<Map<String, Object>> entity =
                new HttpEntity<>(requestBody, headers);

        ResponseEntity<Map> response =
                restTemplate.postForEntity(apiUrl, entity, Map.class);
        
        Map body = response.getBody();

        List choices = (List) body.get("choices");
        Map firstChoice = (Map) choices.get(0);
        Map message = (Map) firstChoice.get("message");

        String content = (String) message.get("content");

        // Remove markdown ```json ``` if present
        content = content.replace("```json", "")
                         .replace("```", "")
                         .trim();

        return content;
    }
}