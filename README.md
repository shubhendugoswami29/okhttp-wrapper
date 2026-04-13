# OkHttp Wrapper

A powerful Java wrapper library over OkHttp with RxJava support, caching, retry mechanisms, and more.

## Features

- **HTTP Methods**: GET, POST, PUT, DELETE with synchronous and asynchronous support
- **Reactive Programming**: RxJava3 integration with `Single` and `Observable`
- **Caching**: Built-in HTTP caching with configurable size and expiration
- **Retry Mechanism**: Exponential backoff retry strategy for failed requests
- **Interceptors**: Request and response interceptors for customization
- **JSON Serialization**: Gson-based JSON serialization/deserialization
- **Error Handling**: Custom exceptions with detailed error information
- **Builder Pattern**: Fluent API for easy configuration

## Installation

Add to your `pom.xml`:

```xml
<dependency>
    <groupId>com.example</groupId>
    <artifactId>okhttp-wrapper</artifactId>
    <version>1.0.0</version>
</dependency>
```

## Quick Start

### Basic Usage

```java
// Create client with default config
HttpClient client = HttpClient.builder().build();

// Synchronous GET
HttpResponse<User> response = client.get("https://api.example.com/users/1", User.class);

// Synchronous POST
User newUser = new User("John", "john@example.com");
HttpResponse<User> created = client.post("https://api.example.com/users", newUser, User.class);
```

### Configuration

```java
HttpClientConfig config = HttpClientConfig.builder()
    .connectTimeout(10, TimeUnit.SECONDS)
    .readTimeout(30, TimeUnit.SECONDS)
    .cacheEnabled(true)
    .cacheSize(10 * 1024 * 1024)  // 10MB cache
    .cacheDirectory(new File("/tmp/cache"))
    .maxRetries(3)
    .retryDelay(1000)  // 1 second initial delay
    .enableLogging(true)
    .build();

HttpClient client = HttpClient.builder()
    .config(config)
    .build();
```

### Reactive (RxJava) Usage

```java
// Async GET with Single
Single<HttpResponse<User>> userSingle = client.getAsync("https://api.example.com/users/1", User.class);

userSingle.subscribe(
    response -> System.out.println("User: " + response.getBody()),
    error -> System.err.println("Error: " + error.getMessage())
);

// Async with Observable
Observable<HttpResponse<User>> userObservable = client.executeAsyncObservable(request, User.class);

userObservable.subscribe(
    response -> System.out.println("Response: " + response.getStatusCode()),
    error -> System.err.println("Error: " + error.getMessage()),
    () -> System.out.println("Completed!")
);
```

### Custom Requests

```java
HttpRequest request = HttpRequest.get("https://api.example.com/search")
    .header("Authorization", "Bearer token123")
    .queryParam("q", "search term")
    .queryParam("limit", "10")
    .build();

HttpResponse<SearchResult> response = client.execute(request, SearchResult.class);
```

### Interceptors

```java
// Request interceptor
RequestInterceptor authInterceptor = request -> {
    return request.toBuilder()
        .header("Authorization", "Bearer " + getToken())
        .build();
};

// Response interceptor
ResponseInterceptor loggingInterceptor = response -> {
    System.out.println("Response: " + response.getStatusCode());
    return response;
};

HttpClientConfig config = HttpClientConfig.builder()
    .addRequestInterceptor(authInterceptor)
    .addResponseInterceptor(loggingInterceptor)
    .build();
```

## Exception Handling

```java
try {
    HttpResponse<User> response = client.get(url, User.class);
} catch (HttpTimeoutException e) {
    // Handle timeout
} catch (RetryExhaustedException e) {
    // All retry attempts failed
    System.out.println("Attempts: " + e.getAttemptCount());
} catch (HttpClientException e) {
    // General HTTP error
    System.out.println("Status: " + e.getStatusCode());
    System.out.println("Body: " + e.getResponseBody());
}
```

## Running Tests

```bash
mvn test
```

## License

MIT License

## Dependencies

- OkHttp 4.12.0
- RxJava 3.1.8
- Gson 2.10.1
- JUnit 5.10.0 (test)
- Mockito 5.5.0 (test)
