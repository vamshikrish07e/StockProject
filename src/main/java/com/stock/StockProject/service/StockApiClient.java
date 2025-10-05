package com.stock.StockProject.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.stock.StockProject.config.StockApiProperties;
import com.stock.StockProject.model.StockQuote;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

@Service
@Slf4j
public class StockApiClient {

    private final WebClient webClient;
    private final StockApiProperties properties;

    public StockApiClient(WebClient webClient, StockApiProperties properties) {
        this.webClient = webClient;
        this.properties = properties;
    }

    public Mono<StockQuote> fetchQuoteBySymbol(String symbol) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/query")  // ✅ fixed path, not full URL
                        .queryParam("function", "GLOBAL_QUOTE")
                        .queryParam("symbol", symbol)
                        .queryParam("apikey", properties.getKey())
                        .build())
                .retrieve()
                .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(),
                        clientResponse -> clientResponse.bodyToMono(String.class)
                                .flatMap(body -> Mono.error(new WebClientResponseException(
                                        "API Error: " + body,
                                        clientResponse.statusCode().value(),
                                        null,
                                        null, null, null))))
                .bodyToMono(JsonNode.class)
                .map(json -> {
                    if (json.has("Note")) {
                        log.warn("Rate limiting response received: {}", json.get("Note").asText());
                        throw new IllegalArgumentException("Rate limit exceeded: " + json.get("Note").asText());
                    }

                    JsonNode quote = json.get("Global Quote");
                    if (quote == null || quote.isEmpty() || quote.get("05. price") == null) {
                        log.warn("Invalid or empty response for symbol '{}': {}", symbol, json.toPrettyString());
                        throw new IllegalArgumentException("No data returned. Possible reasons: invalid symbol or rate limiting.");
                    }

                    return mapToStockQuote(quote);
                })
                .onErrorResume(Mono::error);
    }


    private StockQuote mapToStockQuote(JsonNode quote) {
        return new StockQuote(
                quote.get("01. symbol").asText(),
                quote.get("05. price").asDouble(),
                quote.get("09. change").asDouble(),
                Double.parseDouble(quote.get("10. change percent").asText().replace("%", "")),
                quote.get("07. latest trading day").asText()
        );
    }

    private StockQuote mapTo(JsonNode quote) {
        return new StockQuote(
                quote.get("01. symbol").asText(),
                quote.get("05. price").asDouble(),
                quote.get("09. change").asDouble(),
                Double.parseDouble(quote.get("10. change percent").asText().replace("%", "")),
                quote.get("07. latest trading day").asText()
        );
    }
}

