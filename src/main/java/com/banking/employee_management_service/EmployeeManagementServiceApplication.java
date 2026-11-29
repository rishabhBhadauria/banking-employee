package com.banking.employee_management_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;

@SpringBootApplication
public class EmployeeManagementServiceApplication {
	private static final Logger log = LoggerFactory.getLogger(EmployeeManagementServiceApplication.class);
	public static void main(String[] args) {
		ApplicationContext ctx = SpringApplication.run(EmployeeManagementServiceApplication.class, args);
		for (String name : ctx.getBeanDefinitionNames()) {
//			System.out.println(name + "BEAN Created -> " + ctx.getBean(name).getClass().getName());
		}
		log.info("Hello! {} application is started" , EmployeeManagementServiceApplication.class.getSimpleName());	}

}
