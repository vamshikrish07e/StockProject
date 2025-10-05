package com.stock.StockProject.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StockQuote {

    private String symbol;
    private double price;
    private double change;
    private double percentChange;
    private String timestamp;
}
