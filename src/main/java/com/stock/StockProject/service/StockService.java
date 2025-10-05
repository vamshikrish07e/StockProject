package com.stock.StockProject.service;

import com.stock.StockProject.model.StockQuote;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class StockService {

    private final StockApiClient stockApiClient;

    public StockService(StockApiClient stockApiClient) {
        this.stockApiClient = stockApiClient;
    }

    @Cacheable(value = "quotes", key = "#symbol")
    public Mono<StockQuote> getQuote(String symbol) {
        return stockApiClient.fetchQuoteBySymbol(symbol);
    }

    public Flux<StockQuote> getBatchQuotes(List<String> symbols) {
        return Flux.fromIterable(symbols)
                .flatMap(symbol ->
                        getQuote(symbol)
                                .onErrorResume(ex -> {
                                   // log.warn("Skipping symbol {} due to error: {}", symbol, ex.getMessage());
                                    return Mono.empty();
                                })
                );
    }

}
