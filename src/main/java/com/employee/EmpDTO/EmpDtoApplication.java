package com.employee.EmpDTO;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class EmpDtoApplication {

	public static void main(String[] args) {
		SpringApplication.run(EmpDtoApplication.class, args);
	}

}
