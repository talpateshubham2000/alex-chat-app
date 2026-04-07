package com.example.demo.service;

import java.net.URI;
import java.util.List;
import java.util.Map;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class ChatService {

    @Value("${ai.api.key}")
    private String apiKey;

    @Value("${ai.model}")
    private String model;

    @Value("${ai.api.url}")
    private String apiUrl;

    @Autowired
    private RestTemplate restTemplate;

    public String chat(String userPrompt) {

        // Step 1: Request body तयार करा
        Map<String, Object> requestBody = Map.of(
            "model", model,
            "messages", List.of(
                Map.of("role", "user", "content", userPrompt)
            )
        );

        // Step 2: Headers तयार करा
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        // Step 3: Request object बनवा
        HttpEntity<Map<String, Object>> request =
            new HttpEntity<>(requestBody, headers);

        // Step 4: Groq API ला call करा
        ResponseEntity<Map> response = restTemplate.postForEntity(
        	    URI.create(apiUrl), request, Map.class
        	);

        // Step 5: Response मधून text काढा
        List<Map> choices = (List<Map>) response.getBody().get("choices");
        Map message = (Map) choices.get(0).get("message");
        return (String) message.get("content");
    }
}