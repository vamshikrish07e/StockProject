package com.stock.StockProject.config;


import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI stockQuoteOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Stock Quote API")
                        .description("Real-time stock quote service using external data provider")
                        .version("1.0.0"));
    }
}