package edu.jhcp.springboot.commerce;

import edu.jhcp.springboot.commerce.service.WelcomeService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.ApplicationContext;
import tools.jackson.databind.json.JsonMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class DemoApplicationTests {

    private final ApplicationContext context;

    // En esta prueba JUnit, @Autowired indica a la extensión de Spring cómo resolver el constructor.
    @Autowired
    DemoApplicationTests(ApplicationContext context) {
        this.context = context;
    }

    @Test
    void welcomeServiceIsManagedAsASingleton() {
        assertSame(context.getBean(WelcomeService.class), context.getBean(WelcomeService.class));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/welcome", "/api/welcome/setter", "/api/welcome/field"})
    void welcomeEndpointsReturnTheCurrentServiceResponse(String path, @LocalServerPort int port) throws Exception {
        // Puerto aleatorio: no necesita detener la demo que el estudiante ejecuta en 8080.
        try (HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build()) {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:" + port + path))
                    .timeout(Duration.ofSeconds(10))
                    .GET().build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            assertEquals(200, response.statusCode());
            assertTrue(response.headers().firstValue("Content-Type").orElse("").contains("application/json"));
            var json = JsonMapper.builder().build().readTree(response.body());
            assertEquals(3, json.size());
            assertEquals("Commerce API", json.get("application").asString());
            assertEquals("[Serivce] Bienvenido a nuestra tienda", json.get("message").asString());
            assertEquals("running", json.get("status").asString());
        }
    }
}
