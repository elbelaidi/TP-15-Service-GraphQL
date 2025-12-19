package com.example.banque;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableJpaRepositories
public class BanqueServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(BanqueServiceApplication.class, args);
        System.out.println("Banque Service GraphQL démarré sur http://localhost:8082");
        System.out.println("Interface GraphiQL disponible sur http://localhost:8082/graphiql");
        System.out.println("Console H2 disponible sur http://localhost:8082/h2-console");
    }
}
