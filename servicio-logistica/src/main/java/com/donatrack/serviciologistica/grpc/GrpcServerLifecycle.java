package com.donatrack.serviciologistica.grpc;

import io.grpc.BindableService;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Spring SmartLifecycle manager for hosting the Netty gRPC server on port 9090.
 * Automatically discovers all BindableService beans (including CamionTrackingServiceImpl)
 * and manages graceful startup and shutdown.
 */
@Slf4j
@Component
@edu.umd.cs.findbugs.annotations.SuppressFBWarnings({"EI_EXPOSE_REP", "EI_EXPOSE_REP2"})
public class GrpcServerLifecycle implements SmartLifecycle {

    @Value("${grpc.server.port:9090}")
    private int port;

    @Value("${grpc.server.shutdown-timeout-seconds:30}")
    private long shutdownTimeoutSeconds;

    private final List<BindableService> services;
    private final AtomicBoolean running = new AtomicBoolean(false);
    private Server server;

    public GrpcServerLifecycle(@Autowired(required = false) List<BindableService> services) {
        this.services = services != null ? List.copyOf(services) : List.of();
    }

    public void setPort(int port) {
        this.port = port;
    }

    public void setShutdownTimeoutSeconds(long shutdownTimeoutSeconds) {
        this.shutdownTimeoutSeconds = shutdownTimeoutSeconds;
    }

    @Override
    public void start() {
        if (this.running.get()) {
            return;
        }

        log.info("Starting gRPC server on port {} with {} service(s)...", this.port, this.services.size());
        ServerBuilder<?> serverBuilder = ServerBuilder.forPort(this.port);

        for (BindableService service : this.services) {
            serverBuilder.addService(service);
            log.info("Registered gRPC service: {}", service.getClass().getSimpleName());
        }

        try {
            this.server = serverBuilder.build().start();
            this.running.set(true);
            log.info("gRPC server successfully started and listening on port {}", this.server.getPort());
        } catch (IOException e) {
            log.error("Failed to start gRPC server on port {}", this.port, e);
            throw new IllegalStateException("Could not start gRPC server on port " + this.port, e);
        }
    }

    @Override
    public void stop() {
        if (!this.running.get()) {
            return;
        }

        log.info("Initiating graceful shutdown for gRPC server on port {}...", this.port);
        if (this.server != null) {
            this.server.shutdown();
            try {
                if (!this.server.awaitTermination(this.shutdownTimeoutSeconds, TimeUnit.SECONDS)) {
                    log.warn("gRPC server did not terminate within {}s, forcing shutdownNow()...", this.shutdownTimeoutSeconds);
                    this.server.shutdownNow();
                    if (!this.server.awaitTermination(5, TimeUnit.SECONDS)) {
                        log.error("gRPC server failed to terminate after shutdownNow().");
                    }
                }
            } catch (InterruptedException e) {
                log.warn("Interrupted while awaiting gRPC server shutdown, forcing shutdownNow()...");
                this.server.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
        this.running.set(false);
        log.info("gRPC server shutdown completed.");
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
        // Starts after normal beans, shuts down before infrastructure beans
        return Integer.MAX_VALUE - 100;
    }

    @Override
    public boolean isAutoStartup() {
        return true;
    }

    public int getPort() {
        if (this.server != null) {
            return this.server.getPort();
        }
        return this.port;
    }

    public Server getServer() {
        return this.server;
    }
}
