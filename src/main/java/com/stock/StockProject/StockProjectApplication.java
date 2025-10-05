package com.stock.StockProject;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.stock.StockProject")
public class StockProjectApplication {

	public static void main(String[] args) {
		SpringApplication.run(StockProjectApplication.class, args);
	}

}
