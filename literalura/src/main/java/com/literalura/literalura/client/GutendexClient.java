package com.literalura.literalura.client;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.literalura.literalura.dto.GutendexBookDTO;
import com.literalura.literalura.dto.GutendexResponseDTO;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Optional;

@Component
public class GutendexClient {

    private static final String BASE_URL = "https://gutendex.com/books/";
    private final HttpClient http;
    private final ObjectMapper mapper;

    public GutendexClient() {
        this.http = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.mapper = new ObjectMapper()
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    public Optional<GutendexBookDTO> searchFirstByTitle(String title) {
        try {
            String encoded = URLEncoder.encode(title, StandardCharsets.UTF_8);
            String url = BASE_URL + "?search=" + encoded;
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .timeout(Duration.ofSeconds(20))
                    .header("Accept", "application/json")
                    .build();

            HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());

            if (resp.statusCode() != 200) {
                System.err.println("Gutendex respondió con status " + resp.statusCode());
                return Optional.empty();
            }

            GutendexResponseDTO response = mapper.readValue(resp.body(), GutendexResponseDTO.class);
            if (response.getResults() == null || response.getResults().isEmpty()) {
                return Optional.empty();
            }
            return Optional.of(response.getResults().get(0));

        } catch (IOException | InterruptedException e) {
            System.err.println("Error llamando a Gutendex: " + e.getMessage());
            return Optional.empty();
        }
    }
}
