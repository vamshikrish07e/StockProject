package com.stock.StockProject.controller;

import com.stock.StockProject.model.StockQuote;
import com.stock.StockProject.service.StockService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/quotes")
public class StockController {

    @Autowired
    private StockService stockService;

    @GetMapping("/hello")
    public Mono<String> sayHello() {
        return Mono.just("Hello from Stock API!");
    }
    @Operation(summary = "Get quote by symbol", description = "Returns a real-time quote for a specific stock symbol.")
    @ApiResponse(responseCode = "200", description = "Successful response")
    @ApiResponse(responseCode = "400", description = "Invalid symbol or input")
    @ApiResponse(responseCode = "500", description = "Server or API failure")
    @GetMapping("/{symbol}")
    public Mono<ResponseEntity<StockQuote>> getQuote(@PathVariable String symbol) {
        return stockService.getQuote(symbol)
                .map(ResponseEntity::ok)
                .onErrorResume(ex -> Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST).build()));
    }

    @Operation(summary = "Get batch quotes", description = "Returns real-time quotes for a list of stock symbols.")
    @ApiResponse(responseCode = "200", description = "Successful response")
    @ApiResponse(responseCode = "400", description = "Invalid input")
    @ApiResponse(responseCode = "500", description = "Server or API failure")
    @PostMapping("/batch")
    public Flux<StockQuote> getBatchQuotes(@RequestBody List<String> symbols) {
        return stockService.getBatchQuotes(symbols);
    }
}