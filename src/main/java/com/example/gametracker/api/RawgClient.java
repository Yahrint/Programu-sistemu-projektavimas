package com.example.gametracker.api;

import com.example.gametracker.model.Game;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class RawgClient {
    private static final String BASE_URL = "https://api.rawg.io/api";

    private final String apiKey = System.getenv("RAWG_API_KEY");
    private final HttpClient http = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    public List<Game> search(String query) throws IOException, InterruptedException {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("Set the RAWG_API_KEY environment variable (you can get a free key at rawg.io/apidocs");
        }
        String url = BASE_URL + "/games?key=" + apiKey + "&search="
                + URLEncoder.encode(query,StandardCharsets.UTF_8);

        HttpRequest request = HttpRequest.newBuilder(URI.create(url)).GET().build();
        String body = http.send(request, HttpResponse.BodyHandlers.ofString()).body();

        List<Game> result = new ArrayList<>();
        for (JsonNode node : mapper.readTree(body).path("results")) {
            List<String> genres = new ArrayList<>();
            for (JsonNode x : node.path("genres")){
                genres.add(x.path("name").asText());
            }
            result.add(new Game(node.path("id").asInt(), node.path("name").asText(), genres));
        }
        return result;
    }
}