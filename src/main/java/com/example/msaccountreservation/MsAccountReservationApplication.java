package com.example.msaccountreservation;

import com.example.currency.CurrencyService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class MsAccountReservationApplication {

	@Bean
	CommandLineRunner commandLineRunner(CurrencyService currencyService) {
		return args -> {
			System.out.println(
					currencyService.getExchangeRate("USD", "EUR")
			);
		};
	}

    public static void main(String[] args) {
		SpringApplication.run(MsAccountReservationApplication.class, args);
	}
}
