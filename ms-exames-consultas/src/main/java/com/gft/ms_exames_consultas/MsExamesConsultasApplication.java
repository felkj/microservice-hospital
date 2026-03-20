package com.gft.ms_exames_consultas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class MsExamesConsultasApplication {

	public static void main(String[] args) {
		SpringApplication.run(MsExamesConsultasApplication.class, args);
	}

}
