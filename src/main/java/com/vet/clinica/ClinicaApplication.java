package com.vet.clinica;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Indica que é uma aplicação Spring Boot
@SpringBootApplication
public class ClinicaApplication {

    // Método principal da aplicação
    public static void main(String[] args) {

        // Inicia o sistema
        SpringApplication.run(ClinicaApplication.class, args);
    }
}