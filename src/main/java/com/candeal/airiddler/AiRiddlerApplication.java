package com.candeal.airiddler;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = "com.candeal")
public class AiRiddlerApplication {

	public static void main(String[] args) {
		SpringApplication.run(AiRiddlerApplication.class, args);
	}

}
