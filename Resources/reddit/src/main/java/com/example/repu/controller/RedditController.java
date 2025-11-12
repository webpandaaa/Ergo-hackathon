package com.example.repu.controller;

import com.example.repu.service.RedditFetcherService;
import com.example.repu.service.HuggingFaceService;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/reddit")
public class RedditController {

    private final RedditFetcherService redditFetcherService;
    private final HuggingFaceService huggingFaceService;

    public RedditController(RedditFetcherService redditFetcherService,
                            HuggingFaceService huggingFaceService) {
        this.redditFetcherService = redditFetcherService;
        this.huggingFaceService = huggingFaceService;
    }

    @GetMapping("/analyze")
    public List<Map<String, Object>> analyzeReddit(@RequestParam String company) {
        List<Map<String, Object>> posts = redditFetcherService.fetchRedditPosts(company);

        for (Map<String, Object> post : posts) {
            String text = (String) post.get("text");
            Map<String, Object> sentiment = huggingFaceService.analyzeSentiment(text);
            post.putAll(sentiment);
        }

        return posts;
    }
}
