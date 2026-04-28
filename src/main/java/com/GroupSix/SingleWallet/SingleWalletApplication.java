package com.GroupSix.SingleWallet;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class SingleWalletApplication {

	public static void main(String[] args) {
		SpringApplication.run(SingleWalletApplication.class, args);
		
	}

}
