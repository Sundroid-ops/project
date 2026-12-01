package com.demo.health_dekho_app.dashboard;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;


@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@ActiveProfiles("dev")
class DashboardIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    private String getDashboardUrl() {
        return "http://localhost:" + port +
                "/api/dashboard/registered";
    }

    @Test
void getDashboard_shouldReturnPoliciesFromDatabase_whenJwtIsValid() {

    HttpHeaders headers = new HttpHeaders();
    headers.setBearerAuth(generateValidJwt());

    HttpEntity<Void> request = new HttpEntity<>(headers);

    ResponseEntity<String> response = restTemplate.exchange(
            getDashboardUrl(),
            HttpMethod.GET,
            request,
            String.class
    );

    assertEquals(HttpStatus.OK, response.getStatusCode());

    String body = response.getBody();

    assertNotNull(body);
    assertFalse(body.isBlank());

    System.out.println("Dashboard API Response:");
    System.out.println(body);

    // Verify actual policy data is returned
    assertTrue(body.startsWith("["));
    assertTrue(body.contains("\"policyId\""));
    assertTrue(body.contains("\"policyNumber\""));
    assertTrue(body.contains("\"policyName\""));
    assertTrue(body.contains("\"policyStatus\""));

    System.out.println("Dashboard policies successfully retrieved.");
}

    private String generateValidJwt() {
        return "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJkYXNoQGVtYWlsLmNvbSIsImN1c3RvbWVySWQiOjEsImlhdCI6MTc5NjEwNjEwNiwiZXhwIjoxNzk2MTkyNTA2fQ.n8kRlIgPW33XEFhtdlin31scDsAsQZUxpUxzBvlBehM";
    }
}