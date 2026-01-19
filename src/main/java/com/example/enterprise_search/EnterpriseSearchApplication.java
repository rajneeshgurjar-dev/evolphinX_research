package com.example.enterprise_search;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class EnterpriseSearchApplication {

	public static void main(String[] args) {

        SpringApplication.run(EnterpriseSearchApplication.class, args);

        System.out.println("-------------------------------------------");
        System.out.println("|  Enterprise Search Application Started  |");
        System.out.println("-------------------------------------------");
    }

}
