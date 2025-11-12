package com.example.newsapi.controller;

import com.example.newsapi.model.NewsArticle;
import com.example.newsapi.service.NewsService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/news")
public class NewsController {

    private final NewsService newsService;

    public NewsController(NewsService newsService) {
        this.newsService = newsService;
    }

    @GetMapping("/search")
    public List<NewsArticle> searchNews(@RequestParam String query) {
        return newsService.getNewsWithSentiment(query);
    }
}
