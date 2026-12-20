package com.github.AlexeyKlimanov;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.Map;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
class UserIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

    @Autowired
    private RestTestClient restClient;

    @Test
    void fullCrudLifecycle(){
        restClient.post().uri("/api/users")
                .body(Map.of("name", "Alex", "email", "alex@test.com", "age", 23))
                .exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.id").isNumber();

        restClient.post().uri("/api/users")
                .body(Map.of("name", "Other", "email", "alex@test.com", "age", 30))
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.CONFLICT);

        restClient.get().uri("/api/users/1")
                .exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.name").isEqualTo("Alex");

        restClient.get().uri("/api/users/search?name=Al")
                .exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$[0].name").isEqualTo("Alex");

        restClient.put().uri("/api/users/1")
                .body(Map.of("name", "Alexey", "email", "alexey@test.com", "age", 24))
                .exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.name").isEqualTo("Alexey");

        restClient.delete().uri("/api/users/1")
                .exchange()
                .expectStatus().isNoContent();

        restClient.get().uri("/api/users/1")
                .exchange()
                .expectStatus().isNotFound();
    }
}
