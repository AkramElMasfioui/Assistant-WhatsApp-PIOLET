package com.piolet.piolet_whats;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;


@SpringBootApplication
@EnableAsync
public class PioletWhatsApplication {

	public static void main(String[] args) {
		SpringApplication.run(PioletWhatsApplication.class, args);
	}
}