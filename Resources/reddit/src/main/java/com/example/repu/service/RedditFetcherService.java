package com.example.repu.service;

import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.json.JSONArray;
import org.json.JSONObject;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RedditFetcherService {

    private static final List<String> COMPANY_LIST = List.of("HDFC", "Niva Bupa", "ICICI", "Aditya Birla", "Tata");

    public List<Map<String, Object>> fetchRedditPosts(String query) {
        List<Map<String, Object>> posts = new ArrayList<>();

        try {
            String url = "https://www.reddit.com/search.json?q=" +
                    query.replace(" ", "+") + "&limit=50&sort=new";

            RestTemplate restTemplate = new RestTemplate();

            HttpHeaders headers = new HttpHeaders();
            headers.add("User-Agent", "Mozilla/5.0 (SpringBootBot/0.1)");
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<String> response =
                    restTemplate.exchange(url, HttpMethod.GET, entity, String.class);

            JSONObject json = new JSONObject(response.getBody());
            JSONArray children = json.getJSONObject("data").getJSONArray("children");

            for (int i = 0; i < children.length(); i++) {
                JSONObject postData = children.getJSONObject(i).getJSONObject("data");

                String title = postData.optString("title");
                String text = postData.optString("selftext");
                String content = (title + " " + text).trim();

                String author = postData.optString("author");
                String subreddit = postData.optString("subreddit");
                long createdUtc = postData.optLong("created_utc");
                int numComments = postData.optInt("num_comments");
                String postUrl = "https://reddit.com" + postData.optString("permalink");

                int wordCount = content.split("\\s+").length;
                List<String> keywords = extractKeywords(content);
                List<String> entities = extractEntities(content);
                List<String> companyMentioned = detectCompanies(content);
                boolean isNegativeMention = isNegative(content);

                Map<String, Object> postMap = new HashMap<>();
                postMap.put("text", content);
                postMap.put("author", author);
                postMap.put("subreddit", subreddit);
                postMap.put("created_utc", createdUtc);
                postMap.put("created_date", formatDate(createdUtc));
                postMap.put("post_url", postUrl);
                postMap.put("num_comments", numComments);
                postMap.put("word_count", wordCount);
                postMap.put("keywords", keywords);
                postMap.put("entities", entities);
                postMap.put("company_mentioned", companyMentioned);
                postMap.put("is_negative_mention_of_company", isNegativeMention);

                posts.add(postMap);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return posts;
    }

    private String formatDate(long epochSeconds) {
        Instant instant = Instant.ofEpochSecond(epochSeconds);
        return DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                .withZone(ZoneId.systemDefault())
                .format(instant);
    }

    private List<String> extractKeywords(String text) {
        Set<String> stopwords = Set.of("the", "is", "in", "at", "a", "and", "of", "to", "for", "on", "with");
        Map<String, Long> freq = Arrays.stream(text.toLowerCase().split("\\W+"))
                .filter(w -> !stopwords.contains(w) && w.length() > 2)
                .collect(Collectors.groupingBy(w -> w, Collectors.counting()));

        return freq.entrySet().stream()
                .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
                .limit(10)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    private List<String> extractEntities(String text) {
        return Arrays.stream(text.split("\\s+"))
                .filter(w -> Character.isUpperCase(w.charAt(0)) && w.length() > 1)
                .distinct()
                .collect(Collectors.toList());
    }

    private List<String> detectCompanies(String text) {
        List<String> mentioned = new ArrayList<>();
        for (String company : COMPANY_LIST) {
            if (text.toLowerCase().contains(company.toLowerCase())) {
                mentioned.add(company);
            }
        }
        return mentioned;
    }

    private boolean isNegative(String text) {
        String lower = text.toLowerCase();
        return lower.contains("problem") || lower.contains("issue") || lower.contains("complaint") || lower.contains("bad");
    }
}
