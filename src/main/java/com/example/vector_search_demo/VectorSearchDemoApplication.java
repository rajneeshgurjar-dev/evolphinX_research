package com.example.vector_search_demo;

import com.example.vector_search_demo.service.EmbeddingService;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.List;

@SpringBootApplication
public class VectorSearchDemoApplication {

	public static void main(String[] args) {

        SpringApplication.run(VectorSearchDemoApplication.class, args);
        System.out.println("vector-search-demo app started.");
        System.out.println("----------------------------------------");

	}

}
