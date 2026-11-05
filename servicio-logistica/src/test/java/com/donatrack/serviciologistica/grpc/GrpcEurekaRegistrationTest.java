package com.donatrack.serviciologistica.grpc;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

class GrpcEurekaRegistrationTest {

    private HttpServer mockEurekaServer;
    private int mockEurekaPort;
    private final CopyOnWriteArrayList<String> recordedRequests = new CopyOnWriteArrayList<>();
    private final CopyOnWriteArrayList<String> recordedBodies = new CopyOnWriteArrayList<>();

    @BeforeEach
    void setUp() throws IOException {
        recordedRequests.clear();
        recordedBodies.clear();
    }

    @AfterEach
    void tearDown() {
        if (mockEurekaServer != null) {
            mockEurekaServer.stop(0);
        }
    }

    private void startMockEurekaServer() throws IOException {
        mockEurekaServer = HttpServer.create(new InetSocketAddress(0), 0);
        mockEurekaPort = mockEurekaServer.getAddress().getPort();

        mockEurekaServer.createContext("/eureka/apps/", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                String method = exchange.getRequestMethod();
                String path = exchange.getRequestURI().getPath();
                recordedRequests.add(method + " " + path);

                try (InputStream is = exchange.getRequestBody();
                     ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                    byte[] buffer = new byte[1024];
                    int len;
                    while ((len = is.read(buffer)) != -1) {
                        baos.write(buffer, 0, len);
                    }
                    recordedBodies.add(baos.toString(StandardCharsets.UTF_8));
                }

                if ("POST".equalsIgnoreCase(method)) {
                    exchange.sendResponseHeaders(204, -1);
                } else if ("PUT".equalsIgnoreCase(method)) {
                    exchange.sendResponseHeaders(200, -1);
                } else if ("DELETE".equalsIgnoreCase(method)) {
                    exchange.sendResponseHeaders(200, -1);
                } else {
                    exchange.sendResponseHeaders(405, -1);
                }
                exchange.close();
            }
        });

        mockEurekaServer.start();
    }

    @Test
    @DisplayName("Lifecycle: When eureka.client.enabled=false, start and stop do not make network calls")
    void testDisabledClientLifecycle() {
        GrpcEurekaRegistration registration = new GrpcEurekaRegistration();
        registration.setEurekaClientEnabled(false);
        registration.setEurekaServiceUrl("http://127.0.0.1:59999/eureka/");

        assertThatCode(() -> {
            registration.start();
            assertThat(registration.isRunning()).isTrue();
            assertThat(registration.isRegistered()).isFalse();
            registration.stop();
            assertThat(registration.isRunning()).isFalse();
        }).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Offline Resilience: When Eureka server is unreachable, start does NOT throw exception")
    void testOfflineResilienceWhenEurekaUnreachable() {
        GrpcEurekaRegistration registration = new GrpcEurekaRegistration();
        registration.setEurekaClientEnabled(true);
        // Point to an unavailable local port
        registration.setEurekaServiceUrl("http://127.0.0.1:59998/eureka/");
        registration.setGrpcPort(9090);

        assertThatCode(() -> {
            registration.start();
            assertThat(registration.isRunning()).isTrue();
            // Stop should also be completely safe
            registration.stop();
            assertThat(registration.isRunning()).isFalse();
        }).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Full Registration Flow: Registers gRPC service with port 9090, sends heartbeat, and unregisters")
    void testSuccessfulRegistrationHeartbeatAndDeregistration() throws Exception {
        startMockEurekaServer();

        GrpcEurekaRegistration registration = new GrpcEurekaRegistration();
        registration.setEurekaClientEnabled(true);
        registration.setEurekaServiceUrl("http://127.0.0.1:" + mockEurekaPort + "/eureka/");
        registration.setGrpcPort(9090);

        // 1. Start lifecycle (performs initial registration)
        registration.start();
        assertThat(registration.isRunning()).isTrue();
        assertThat(registration.isRegistered()).isTrue();

        assertThat(recordedRequests).anyMatch(req -> req.startsWith("POST /eureka/apps/SERVICIO-LOGISTICA-GRPC"));
        assertThat(recordedBodies).anyMatch(body ->
                body.contains("\"app\": \"SERVICIO-LOGISTICA-GRPC\"") &&
                body.contains("\"$\": 9090") &&
                body.contains("\"vipAddress\": \"servicio-logistica-grpc\"") &&
                body.contains("\"grpc-port\": \"9090\"")
        );

        // 2. Heartbeat execution
        int heartbeatStatus = registration.sendHeartbeat();
        assertThat(heartbeatStatus).isEqualTo(200);
        assertThat(recordedRequests).anyMatch(req -> req.startsWith("PUT /eureka/apps/SERVICIO-LOGISTICA-GRPC/"));

        // 3. Stop lifecycle (performs unregistration)
        registration.stop();
        assertThat(registration.isRunning()).isFalse();
        assertThat(registration.isRegistered()).isFalse();
        assertThat(recordedRequests).anyMatch(req -> req.startsWith("DELETE /eureka/apps/SERVICIO-LOGISTICA-GRPC/"));
    }

    @Test
    @DisplayName("SmartLifecycle Contracts: isAutoStartup, getPhase, and stop with callback")
    void testSmartLifecycleContracts() {
        GrpcEurekaRegistration registration = new GrpcEurekaRegistration();
        registration.setEurekaClientEnabled(false);

        assertThat(registration.isAutoStartup()).isTrue();
        assertThat(registration.getPhase()).isEqualTo(Integer.MAX_VALUE - 50);

        registration.start();
        assertThat(registration.isRunning()).isTrue();

        AtomicBoolean callbackCalled = new AtomicBoolean(false);
        registration.stop(() -> callbackCalled.set(true));

        assertThat(registration.isRunning()).isFalse();
        assertThat(callbackCalled.get()).isTrue();
    }
}
