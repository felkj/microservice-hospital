package com.gft.ms_doenca_sintoma;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class MsDoencasExamesSintomas {

	public static void main(String[] args) {
		SpringApplication.run(MsDoencasExamesSintomas.class, args);
	}

}
