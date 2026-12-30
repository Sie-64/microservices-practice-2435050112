package com.zjgsu.zxy.userservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.zjgsu.zxy.common.*;

@SpringBootApplication
@org.springframework.context.annotation.Import({ApiErrors.class, Messaging.class})
public class UserServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(UserServiceApplication.class, args);
	}

}
