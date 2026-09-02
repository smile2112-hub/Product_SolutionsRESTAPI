package com.zest.zest;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EntityScan(basePackages = "com.zest.zest.entity")
@EnableJpaRepositories(basePackages = "com.zest.zest.repository")
public class ZestApplication {

	public static void main(String[] args) {
		SpringApplication.run(ZestApplication.class, args);
	}

}
