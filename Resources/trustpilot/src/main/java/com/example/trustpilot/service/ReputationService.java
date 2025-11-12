package com.example.trustpilot.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

@Service
public class ReputationService {

    public List<String> fetchReviews(String keyword) {
        // Example mock Trustpilot API call (replace with real endpoint)
        String apiUrl = "https://api.trustpilot.com/v1/business-units/search?name=" + keyword;
        RestTemplate restTemplate = new RestTemplate();

        // Example: just returning dummy text for now
        List<String> reviews = new ArrayList<>();
        reviews.add("LIC is a reliable insurance company.");
        reviews.add("Had a bad experience with LIC customer service.");
        reviews.add("LIC policies are decent but not great.");

        return reviews;
    }
}
