package com.zjgsu.zxy.vehicleservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.zjgsu.zxy.common.*;

@SpringBootApplication
@org.springframework.context.annotation.Import({ApiErrors.class})
public class VehicleServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(VehicleServiceApplication.class, args);
	}

}
