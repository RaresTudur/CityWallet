package com.citywallet.citywallet;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CitywalletApplication {

	public static void main(String[] args) {
		SpringApplication.run(CitywalletApplication.class, args);
	}

}
