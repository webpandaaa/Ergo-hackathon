package com.example.newsapi.service;

import com.example.newsapi.model.NewsArticle;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import io.github.cdimascio.dotenv.Dotenv;

import java.util.*;

@Service
public class NewsService {
    private static final Dotenv dotenv = Dotenv.load();

    
    private String newsApiKey = dotenv.get("NEWSAPI_TOKEN")

    private String huggingFaceKey = dotenv.get("HUGGINGFACE_TOKEN")

//    private final String HUGGINGFACE_MODEL = "tabularisai/multilingual-sentiment-analysis";

    // ✅ Define your keyword list here
    private static final List<String> KEYWORDS = Arrays.asList(
            "insurance", "life", "Health", "Business", "property",
            "Travel", "take", "loan", "Company","Ergo","Individual"
    );

    public List<NewsArticle> getNewsWithSentiment(String query) {
        List<NewsArticle> articles = new ArrayList<>();
        String url = "https://newsapi.org/v2/everything?q=" + query + "&language=en&apiKey=" + newsApiKey;

        RestTemplate restTemplate = new RestTemplate();
        String response = restTemplate.getForObject(url, String.class);

        JSONObject json = new JSONObject(response);
        JSONArray newsArray = json.getJSONArray("articles");

        for (int i = 0; i < newsArray.length(); i++) {
            JSONObject obj = newsArray.getJSONObject(i);

            JSONObject source = obj.optJSONObject("source");
            String sourceId = source != null ? source.optString("id") : null;
            String sourceName = source != null ? source.optString("name") : null;

            String author = obj.optString("author");
            String title = obj.optString("title");
            String description = obj.optString("description");
            String articleUrl = obj.optString("url");
            String urlToImage = obj.optString("urlToImage");
            String publishedAt = obj.optString("publishedAt");
            String content = obj.optString("content");

            // Combine text to check for keywords
            String combinedText = (title + " " + description + " " + content).toLowerCase();

            // ✅ Only include if any keyword matches
            boolean matchesKeyword = KEYWORDS.stream().anyMatch(combinedText::contains);

            if (matchesKeyword) {
                // Perform sentiment analysis
                String sentiment = analyzeSentiment(
                        (description != null && !description.isEmpty()) ? description : content
                );

                NewsArticle article = new NewsArticle(
                        sourceId, sourceName, author, title, description,
                        articleUrl, urlToImage, publishedAt, content, sentiment
                );
                articles.add(article);
            }
        }

        return articles;
    }

    // ✅ Sentiment Analysis using Hugging Face
    private String analyzeSentiment(String text) {
        if (text == null || text.isEmpty()) return "neutral";

        String apiUrl = "https://router.huggingface.co/hf-inference/models/tabularisai/multilingual-sentiment-analysis";
        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.set("Authorization", "Bearer " + huggingFaceKey);

        JSONObject body = new JSONObject();
        body.put("inputs", text);

        HttpEntity<String> entity = new HttpEntity<>(body.toString(), headers);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(apiUrl, entity, String.class);
            JSONArray outerArray = new JSONArray(response.getBody());

            // Handle nested array case
            JSONArray innerArray;
            if (outerArray.get(0) instanceof JSONArray) {
                innerArray = outerArray.getJSONArray(0);
            } else {
                innerArray = outerArray;
            }

            JSONObject resultObj = innerArray.getJSONObject(0);
            String label = resultObj.getString("label");

            return label.toLowerCase(); // positive, negative, neutral
        } catch (Exception e) {
            e.printStackTrace();
            return "neutral";
        }
    }
}
