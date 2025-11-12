package com.example.repu.service;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import io.github.cdimascio.dotenv.Dotenv;

import java.util.*;

@Service
public class HuggingFaceService {

    private static final Dotenv dotenv = Dotenv.load();
    
    private static final String API_URL =
            "https://router.huggingface.co/hf-inference/models/tabularisai/multilingual-sentiment-analysis";

    private static final String API_KEY = dotenv.get("HUGGINGFACE_TOKEN");

    public Map<String, Object> analyzeSentiment(String text) {
        Map<String, Object> result = new HashMap<>();
        RestTemplate restTemplate = new RestTemplate();

        try {
            // ✅ Hard truncate the text safely to 512 characters
            text = truncateTextByCharacters(text, 512);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setAccept(List.of(MediaType.APPLICATION_JSON));
            headers.setBearerAuth(API_KEY);

            JSONObject requestBody = new JSONObject();
            requestBody.put("inputs", text);

            HttpEntity<String> entity = new HttpEntity<>(requestBody.toString(), headers);
            ResponseEntity<String> response =
                    restTemplate.exchange(API_URL, HttpMethod.POST, entity, String.class);

            JSONArray outerArray = new JSONArray(response.getBody());
            JSONArray innerArray = outerArray.getJSONArray(0);
            JSONObject sentimentObj = innerArray.getJSONObject(0);

            result.put("label", sentimentObj.getString("label"));
            result.put("score", sentimentObj.getDouble("score"));

        } catch (HttpClientErrorException e) {
            System.err.println("HTTP Error: " + e.getStatusCode() + " - " + e.getResponseBodyAsString());
            result.put("label", "ERROR_HTTP");
            result.put("score", 0);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("label", "ERROR");
            result.put("score", 0);
        }

        return result;
    }

    /**
     * Truncate the text to a safe maximum of 512 characters.
     * This ensures it never exceeds the Hugging Face input size.
     */
    private String truncateTextByCharacters(String text, int maxLength) {
        if (text == null) return "";
        if (text.length() <= maxLength) return text;
        return text.substring(0, maxLength);
    }
}
