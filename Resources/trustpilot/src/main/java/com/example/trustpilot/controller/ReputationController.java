package com.example.trustpilot.controller;


import com.example.trustpilot.service.ReputationService;
import com.example.trustpilot.util.SentimentAnalyzer;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/reputation")
public class ReputationController {

    private final ReputationService reputationService;
    private final SentimentAnalyzer sentimentAnalyzer;

    public ReputationController(ReputationService reputationService, SentimentAnalyzer sentimentAnalyzer) {
        this.reputationService = reputationService;
        this.sentimentAnalyzer = sentimentAnalyzer;
    }

    @GetMapping("/analyze")
    public Map<String, List<String>> analyzeReputation(@RequestParam String keyword) {
        List<String> reviews = reputationService.fetchReviews(keyword);

        Map<String, List<String>> results = new HashMap<>();
        results.put("POSITIVE", new ArrayList<>());
        results.put("NEGATIVE", new ArrayList<>());
        results.put("NEUTRAL", new ArrayList<>());

        for (String review : reviews) {
            String sentiment = sentimentAnalyzer.analyzeSentiment(review);
            if (sentiment.equalsIgnoreCase("POSITIVE"))
                results.get("POSITIVE").add(review);
            else if (sentiment.equalsIgnoreCase("NEGATIVE"))
                results.get("NEGATIVE").add(review);
            else
                results.get("NEUTRAL").add(review);
        }

        return results;
    }
}

