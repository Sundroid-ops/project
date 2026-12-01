package com.demo.health_dekho_app.policies;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
class AvailablePoliciesIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    private static final String TOKEN = 
        "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJkYXNoQGVtYWlsLmNvbSIsImN1c3RvbWVySWQiOjEsImlhdCI6MTc5NjEwNjEwNiwiZXhwIjoxNzk2MTkyNTA2fQ.n8kRlIgPW33XEFhtdlin31scDsAsQZUxpUxzBvlBehM";

    private String getAvailablePoliciesUrl() {
        return "http://localhost:" + port +
                "/api/products/available?pageNumber=0&pageSize=10";
    }

    @Test
    void getAvailablePolicies_shouldReturn200_whenJwtIsValid() {

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(TOKEN);

        HttpEntity<Void> request = new HttpEntity<>(headers);

        ResponseEntity<String> response = restTemplate.exchange(
                getAvailablePoliciesUrl(),
                HttpMethod.GET,
                request,
                String.class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void getAvailablePolicies_shouldReturn401_whenJwtIsMissing() {

        ResponseEntity<String> response = restTemplate.getForEntity(
                getAvailablePoliciesUrl(),
                String.class
        );

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    @Test
    void getAvailablePolicies_shouldReturn401_whenJwtIsInvalid() {

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth("invalid.jwt.token");

        HttpEntity<Void> request = new HttpEntity<>(headers);

        ResponseEntity<String> response = restTemplate.exchange(
                getAvailablePoliciesUrl(),
                HttpMethod.GET,
                request,
                String.class
        );

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    @Test
    void getAvailablePolicies_shouldReturnProductsFromDatabase() {

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(TOKEN);

        HttpEntity<Void> request = new HttpEntity<>(headers);

        ResponseEntity<String> response = restTemplate.exchange(
                getAvailablePoliciesUrl(),
                HttpMethod.GET,
                request,
                String.class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());

        assertNotNull(response.getBody());
        assertFalse(response.getBody().isBlank());

        System.out.println("Available Policies API Response:");
        System.out.println(response.getBody());

        assertTrue(response.getBody().contains("\"content\""));
        assertTrue(response.getBody().contains("\"productId\""));
        assertTrue(response.getBody().contains("\"productName\"") ||
                response.getBody().contains("\"policyName\""));
    }
}
