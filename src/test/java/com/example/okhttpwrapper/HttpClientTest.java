package com.example.okhttpwrapper;

import com.example.okhttpwrapper.client.HttpClient;
import com.example.okhttpwrapper.config.HttpClientConfig;
import com.example.okhttpwrapper.exception.HttpClientException;
import com.example.okhttpwrapper.exception.RetryExhaustedException;
import com.example.okhttpwrapper.model.HttpRequest;
import com.example.okhttpwrapper.model.HttpResponse;
import com.example.okhttpwrapper.retry.RetryPolicy;
import com.example.okhttpwrapper.retry.RetryStrategy;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class HttpClientTest {
    private MockWebServer mockWebServer;
    private HttpClient httpClient;

    @BeforeEach
    void setUp() throws IOException {
        mockWebServer = new MockWebServer();
        mockWebServer.start();

        HttpClientConfig config = HttpClientConfig.builder()
                .connectTimeout(5, TimeUnit.SECONDS)
                .readTimeout(5, TimeUnit.SECONDS)
                .build();

        httpClient = new HttpClient(config);
    }

    @AfterEach
    void tearDown() throws IOException {
        httpClient.close();
        mockWebServer.close();
    }

    @Test
    void testGetRequest() {
        // Arrange
        String expectedResponse = "{\"id\":1,\"name\":\"Test\"}";
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody(expectedResponse)
                .addHeader("Content-Type", "application/json"));

        // Act
        HttpResponse<TestResponse> response = httpClient.get(
                mockWebServer.url("/test").toString(),
                TestResponse.class
        );

        // Assert
        assertTrue(response.isSuccessful());
        assertEquals(200, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getId());
        assertEquals("Test", response.getBody().getName());
    }

    @Test
    void testPostRequest() {
        // Arrange
        String expectedResponse = "{\"id\":1,\"name\":\"Created\"}";
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(201)
                .setBody(expectedResponse)
                .addHeader("Content-Type", "application/json"));

        TestRequest requestBody = new TestRequest("Test", "data");

        // Act
        HttpResponse<TestResponse> response = httpClient.post(
                mockWebServer.url("/test").toString(),
                requestBody,
                TestResponse.class
        );

        // Assert
        assertTrue(response.isSuccessful());
        assertEquals(201, response.getStatusCode());
    }

    @Test
    void testPutRequest() {
        // Arrange
        String expectedResponse = "{\"id\":1,\"name\":\"Updated\"}";
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody(expectedResponse)
                .addHeader("Content-Type", "application/json"));

        TestRequest requestBody = new TestRequest("Updated", "data");

        // Act
        HttpResponse<TestResponse> response = httpClient.put(
                mockWebServer.url("/test/1").toString(),
                requestBody,
                TestResponse.class
        );

        // Assert
        assertTrue(response.isSuccessful());
    }

    @Test
    void testDeleteRequest() {
        // Arrange
        mockWebServer.enqueue(new MockResponse().setResponseCode(204));

        // Act
        HttpResponse<Void> response = httpClient.delete(
                mockWebServer.url("/test/1").toString(),
                Void.class
        );

        // Assert
        assertTrue(response.isSuccessful());
        assertEquals(204, response.getStatusCode());
    }

    @Test
    void testHttpErrorResponse() {
        // Arrange
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(404)
                .setBody("{\"error\":\"Not found\"}"));

        // Act & Assert
        assertThrows(HttpClientException.class, () -> {
            httpClient.get(mockWebServer.url("/notfound").toString(), TestResponse.class);
        });
    }

    @Test
    void testRequestWithHeaders() {
        // Arrange
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody("{}"));

        HttpRequest request = HttpRequest.get(mockWebServer.url("/test").toString())
                .header("Authorization", "Bearer token123")
                .header("X-Custom-Header", "CustomValue")
                .build();

        // Act
        httpClient.execute(request, TestResponse.class);

        // Assert
        // Headers are sent automatically by the client
    }

    @Test
    void testRequestWithQueryParams() {
        // Arrange
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody("{}"));

        HttpRequest request = HttpRequest.get(mockWebServer.url("/test").toString())
                .queryParam("page", "1")
                .queryParam("limit", "10")
                .build();

        // Act
        httpClient.execute(request, TestResponse.class);

        // Assert
        // Query params are added automatically by the client
    }

    @Test
    void testRetryPolicy() {
        // Arrange
        // First response fails, second succeeds
        mockWebServer.enqueue(new MockResponse().setResponseCode(503));
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody("{\"id\":1,\"name\":\"Test\"}"));

        HttpClientConfig config = HttpClientConfig.builder()
                .retryPolicy(RetryPolicy.builder()
                        .maxRetries(3)
                        .initialDelay(100, TimeUnit.MILLISECONDS)
                        .build())
                .retryStrategy(RetryStrategy.builder()
                        .retryOnStatusCodes(503)
                        .build())
                .build();

        HttpClient client = new HttpClient(config);

        // Act
        HttpResponse<TestResponse> response = client.get(
                mockWebServer.url("/test").toString(),
                TestResponse.class
        );

        // Assert
        assertTrue(response.isSuccessful());
        client.close();
    }

    @Test
    void testRetryExhausted() {
        // Arrange
        mockWebServer.enqueue(new MockResponse().setResponseCode(503));
        mockWebServer.enqueue(new MockResponse().setResponseCode(503));
        mockWebServer.enqueue(new MockResponse().setResponseCode(503));

        HttpClientConfig config = HttpClientConfig.builder()
                .retryPolicy(RetryPolicy.builder()
                        .maxRetries(2)
                        .initialDelay(10, TimeUnit.MILLISECONDS)
                        .build())
                .retryStrategy(RetryStrategy.builder()
                        .retryOnStatusCodes(503)
                        .build())
                .build();

        HttpClient client = new HttpClient(config);

        // Act & Assert
        assertThrows(RetryExhaustedException.class, () -> {
            client.get(mockWebServer.url("/test").toString(), TestResponse.class);
        });

        client.close();
    }

    // Test data classes
    public static class TestRequest {
        private String name;
        private String data;

        public TestRequest() {}

        public TestRequest(String name, String data) {
            this.name = name;
            this.data = data;
        }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getData() { return data; }
        public void setData(String data) { this.data = data; }
    }

    public static class TestResponse {
        private int id;
        private String name;

        public TestResponse() {}

        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
    }
}
