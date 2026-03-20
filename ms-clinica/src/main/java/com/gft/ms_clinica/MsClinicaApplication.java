package com.gft.ms_clinica;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class MsClinicaApplication {

	public static void main(String[] args) {
		SpringApplication.run(MsClinicaApplication.class, args);
	}

}
