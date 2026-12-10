package com.koda.kodamovie;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class KodamovieApplication {

	public static void main(String[] args) {
		SpringApplication.run(KodamovieApplication.class, args);
	}

}
