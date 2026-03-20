package com.gft.ms_c_cirurgico_lab_exames;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class MsCCirurgicoLabExamesApplication {

	public static void main(String[] args) {
		SpringApplication.run(MsCCirurgicoLabExamesApplication.class, args);
	}

}
