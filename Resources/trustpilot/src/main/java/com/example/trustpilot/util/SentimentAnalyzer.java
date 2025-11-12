package com.example.trustpilot.util;


import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;
import org.json.JSONArray;
import io.github.cdimascio.dotenv.Dotenv;

import java.util.*;

@Component
public class SentimentAnalyzer {
    private static final Dotenv dotenv = Dotenv.load();

    private static final String HF_API_URL = "https://router.huggingface.co/hf-inference/models/tabularisai/multilingual-sentiment-analysis";
    private static final String HF_API_TOKEN = dotenv.get("HUGGINGFACE_TOKEN");

    public String analyzeSentiment(String text) {
        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", HF_API_TOKEN);

        Map<String, String> body = new HashMap<>();
        body.put("inputs", text);

        HttpEntity<Map<String, String>> request = new HttpEntity<>(body, headers);

        ResponseEntity<String> response = restTemplate.postForEntity(HF_API_URL, request, String.class);

        JSONArray arr = new JSONArray(response.getBody()).getJSONArray(0);
        String label = arr.getJSONObject(0).getString("label");

        return label; 
    }
}

