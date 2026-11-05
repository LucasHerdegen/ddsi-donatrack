package com.donatrack.serviciologistica.grpc;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.InetAddress;
import java.net.URI;
import java.net.UnknownHostException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Spring SmartLifecycle component that automatically registers the gRPC server instance
 * (servicio-logistica-grpc on port 9090) with Eureka Service Registry.
 *
 * <p>Handles dynamic registration, periodic heartbeats, clean unregistration upon shutdown,
 * and graceful fallback when Eureka is unavailable (offline resilience without failing startup).</p>
 */
@Slf4j
@Component
@SuppressFBWarnings({"EI_EXPOSE_REP", "EI_EXPOSE_REP2"})
public class GrpcEurekaRegistration implements SmartLifecycle {

    public static final String APP_NAME = "SERVICIO-LOGISTICA-GRPC";
    public static final String VIP_ADDRESS = "servicio-logistica-grpc";

    @Value("${eureka.client.enabled:true}")
    private boolean eurekaClientEnabled = true;

    @Value("${eureka.client.service-url.defaultZone:http://localhost:8761/eureka/}")
    private String eurekaServiceUrl = "http://localhost:8761/eureka/";

    @Value("${grpc.server.port:9090}")
    private int grpcPort = 9090;

    @Value("${eureka.instance.prefer-ip-address:true}")
    private boolean preferIpAddress = true;

    @Value("${eureka.instance.instance-id:}")
    private String configuredInstanceId = "";

    @Value("${eureka.instance.hostname:localhost}")
    private String configuredHostname = "localhost";

    @Value("${eureka.instance.ip-address:127.0.0.1}")
    private String configuredIpAddress = "127.0.0.1";

    private long heartbeatIntervalSeconds = 30;

    private final AtomicBoolean running = new AtomicBoolean(false);
    private final AtomicBoolean registered = new AtomicBoolean(false);

    private ScheduledExecutorService heartbeatScheduler;
    private HttpClient httpClient;
    private String resolvedInstanceId;
    private String resolvedHostName;
    private String resolvedIpAddr;

    public GrpcEurekaRegistration() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(3))
                .build();
    }

    public GrpcEurekaRegistration(HttpClient httpClient) {
        this.httpClient = httpClient != null ? httpClient : HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(3))
                .build();
    }

    @Override
    public void start() {
        if (this.running.get()) {
            return;
        }

        initializeHostAndInstanceInfo();

        if (!this.eurekaClientEnabled) {
            log.info("Eureka registration disabled for gRPC service (eureka.client.enabled=false).");
            this.running.set(true);
            return;
        }

        log.info("Starting Eureka registration for gRPC service [{}] on port {} targeting [{}]...",
                APP_NAME, this.grpcPort, getNormalizedEurekaUrl());

        // Perform initial registration attempt (graceful failure if Eureka is offline)
        try {
            int statusCode = register();
            if (statusCode >= 200 && statusCode < 300) {
                log.info("Successfully registered [{}] with Eureka (HTTP {}).", APP_NAME, statusCode);
            } else {
                log.warn("Eureka registration returned non-2xx status (HTTP {}). Will retry during heartbeat.", statusCode);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("Interrupted during initial Eureka registration for [{}].", APP_NAME);
        } catch (IOException | RuntimeException e) {
            log.warn("Eureka service registry currently unavailable at [{}] ({}: {}). Startup continuing normally; heartbeat will retry.",
                    getNormalizedEurekaUrl(), e.getClass().getSimpleName(), e.getMessage());
        }

        // Start periodic heartbeat scheduler
        this.heartbeatScheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread thread = new Thread(r, "eureka-grpc-heartbeat");
            thread.setDaemon(true);
            return thread;
        });

        this.heartbeatScheduler.scheduleAtFixedRate(
                this::sendHeartbeatSafe,
                this.heartbeatIntervalSeconds,
                this.heartbeatIntervalSeconds,
                TimeUnit.SECONDS
        );

        this.running.set(true);
    }

    @Override
    public void stop() {
        if (!this.running.get()) {
            return;
        }

        log.info("Stopping Eureka gRPC registration for [{}]...", APP_NAME);

        // Cancel heartbeat scheduler
        if (this.heartbeatScheduler != null && !this.heartbeatScheduler.isShutdown()) {
            this.heartbeatScheduler.shutdownNow();
            try {
                if (!this.heartbeatScheduler.awaitTermination(2, TimeUnit.SECONDS)) {
                    log.warn("Heartbeat scheduler did not terminate within timeout.");
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        // Deregister from Eureka if client was enabled and registered
        if (this.eurekaClientEnabled && this.registered.get()) {
            try {
                int status = deregister();
                log.info("Deregistered [{}] from Eureka (HTTP {}).", APP_NAME, status);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.warn("Interrupted while unregistering [{}] from Eureka.", APP_NAME);
            } catch (IOException | RuntimeException e) {
                log.warn("Failed to unregister [{}] from Eureka upon shutdown: {}", APP_NAME, e.getMessage());
            } finally {
                this.registered.set(false);
            }
        }

        this.running.set(false);
    }

    @Override
    public void stop(Runnable callback) {
        try {
            stop();
        } finally {
            callback.run();
        }
    }

    @Override
    public boolean isRunning() {
        return this.running.get();
    }

    @Override
    public int getPhase() {
        // Starts after GrpcServerLifecycle (phase Integer.MAX_VALUE - 100)
        return Integer.MAX_VALUE - 50;
    }

    @Override
    public boolean isAutoStartup() {
        return true;
    }

    /**
     * Sends registration POST to Eureka REST API: POST /eureka/apps/{APP_NAME}
     */
    public int register() throws IOException, InterruptedException {
        initializeHostAndInstanceInfo();
        String url = getNormalizedEurekaUrl() + "apps/" + APP_NAME;
        String jsonPayload = buildRegistrationJson();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(4))
                .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                .build();

        HttpResponse<String> response = this.httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        int status = response.statusCode();
        if (status >= 200 && status < 300) {
            this.registered.set(true);
        }
        return status;
    }

    /**
     * Sends heartbeat PUT to Eureka REST API: PUT /eureka/apps/{APP_NAME}/{instanceId}
     * If 404 (Not Found), instance was expired or Eureka restarted, re-registers automatically.
     */
    public int sendHeartbeat() throws IOException, InterruptedException {
        String url = getNormalizedEurekaUrl() + "apps/" + APP_NAME + "/" + this.resolvedInstanceId;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(4))
                .PUT(HttpRequest.BodyPublishers.noBody())
                .build();

        HttpResponse<String> response = this.httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        int status = response.statusCode();

        if (status == 404) {
            log.info("Eureka returned 404 for heartbeat; re-registering [{}]...", APP_NAME);
            register();
        } else if (status >= 200 && status < 300) {
            this.registered.set(true);
        }
        return status;
    }

    /**
     * Safe heartbeat runner for scheduled execution catching all exceptions.
     */
    private void sendHeartbeatSafe() {
        try {
            int status = sendHeartbeat();
            log.debug("Heartbeat for [{}] sent successfully (HTTP {}).", APP_NAME, status);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.debug("Heartbeat interrupted for [{}].", APP_NAME);
        } catch (IOException | RuntimeException e) {
            log.debug("Heartbeat attempt for [{}] failed: {}", APP_NAME, e.getMessage());
        }
    }

    /**
     * Sends deregistration DELETE to Eureka REST API: DELETE /eureka/apps/{APP_NAME}/{instanceId}
     */
    public int deregister() throws IOException, InterruptedException {
        String url = getNormalizedEurekaUrl() + "apps/" + APP_NAME + "/" + this.resolvedInstanceId;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(3))
                .DELETE()
                .build();

        HttpResponse<String> response = this.httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        this.registered.set(false);
        return response.statusCode();
    }

    private void initializeHostAndInstanceInfo() {
        if (this.resolvedHostName != null && this.resolvedInstanceId != null) {
            return;
        }

        try {
            InetAddress localHost = InetAddress.getLocalHost();
            this.resolvedHostName = localHost.getHostName();
            this.resolvedIpAddr = localHost.getHostAddress();
        } catch (UnknownHostException e) {
            this.resolvedHostName = this.configuredHostname != null ? this.configuredHostname : "localhost";
            this.resolvedIpAddr = this.configuredIpAddress != null ? this.configuredIpAddress : "127.0.0.1";
        }

        if (this.configuredInstanceId != null && !this.configuredInstanceId.isBlank()) {
            this.resolvedInstanceId = this.configuredInstanceId;
        } else {
            String hostForId = this.preferIpAddress ? this.resolvedIpAddr : this.resolvedHostName;
            this.resolvedInstanceId = hostForId + ":" + VIP_ADDRESS + ":" + this.grpcPort;
        }
    }

    private String getNormalizedEurekaUrl() {
        String url = this.eurekaServiceUrl != null ? this.eurekaServiceUrl.trim() : "http://localhost:8761/eureka/";
        if (!url.endsWith("/")) {
            url += "/";
        }
        return url;
    }

    private String buildRegistrationJson() {
        return "{\n" +
                "  \"instance\": {\n" +
                "    \"instanceId\": \"" + this.resolvedInstanceId + "\",\n" +
                "    \"hostName\": \"" + this.resolvedHostName + "\",\n" +
                "    \"app\": \"" + APP_NAME + "\",\n" +
                "    \"ipAddr\": \"" + this.resolvedIpAddr + "\",\n" +
                "    \"status\": \"UP\",\n" +
                "    \"overriddenStatus\": \"UNKNOWN\",\n" +
                "    \"port\": {\n" +
                "      \"$\": " + this.grpcPort + ",\n" +
                "      \"@enabled\": \"true\"\n" +
                "    },\n" +
                "    \"securePort\": {\n" +
                "      \"$\": 443,\n" +
                "      \"@enabled\": \"false\"\n" +
                "    },\n" +
                "    \"countryId\": 1,\n" +
                "    \"dataCenterInfo\": {\n" +
                "      \"@class\": \"com.netflix.appinfo.InstanceInfo$DefaultDataCenterInfo\",\n" +
                "      \"name\": \"MyOwn\"\n" +
                "    },\n" +
                "    \"metadata\": {\n" +
                "      \"grpc-port\": \"" + this.grpcPort + "\",\n" +
                "      \"grpc-service\": \"" + VIP_ADDRESS + "\"\n" +
                "    },\n" +
                "    \"vipAddress\": \"" + VIP_ADDRESS + "\",\n" +
                "    \"secureVipAddress\": \"" + VIP_ADDRESS + "\",\n" +
                "    \"isCoordinatingDiscoveryServer\": \"false\"\n" +
                "  }\n" +
                "}";
    }

    // Setters and getters for testing and lifecycle inspection
    public boolean isEurekaClientEnabled() {
        return eurekaClientEnabled;
    }

    public void setEurekaClientEnabled(boolean eurekaClientEnabled) {
        this.eurekaClientEnabled = eurekaClientEnabled;
    }

    public String getEurekaServiceUrl() {
        return eurekaServiceUrl;
    }

    public void setEurekaServiceUrl(String eurekaServiceUrl) {
        this.eurekaServiceUrl = eurekaServiceUrl;
    }

    public int getGrpcPort() {
        return grpcPort;
    }

    public void setGrpcPort(int grpcPort) {
        this.grpcPort = grpcPort;
    }

    public String getInstanceId() {
        initializeHostAndInstanceInfo();
        return resolvedInstanceId;
    }

    public boolean isRegistered() {
        return registered.get();
    }

    public void setHeartbeatIntervalSeconds(long seconds) {
        this.heartbeatIntervalSeconds = seconds;
    }

    public void setHttpClient(HttpClient httpClient) {
        this.httpClient = httpClient;
    }
}
