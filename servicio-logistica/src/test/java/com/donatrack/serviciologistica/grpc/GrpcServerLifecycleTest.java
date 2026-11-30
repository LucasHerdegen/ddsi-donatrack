package com.donatrack.serviciologistica.grpc;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GrpcServerLifecycleTest {

    @Test
    @DisplayName("Lifecycle starts on ephemeral port and stops cleanly")
    void testStartupAndShutdownOnEphemeralPort() throws InterruptedException {
        GrpcServerLifecycle lifecycle = new GrpcServerLifecycle(List.of());
        lifecycle.setPort(0);
        lifecycle.setShutdownTimeoutSeconds(5);

        assertFalse(lifecycle.isRunning());

        lifecycle.start();
        assertTrue(lifecycle.isRunning());
        assertTrue(lifecycle.getPort() > 0);
        assertNotNull(lifecycle.getServer());

        ManagedChannel channel = ManagedChannelBuilder.forAddress("localhost", lifecycle.getPort())
                .usePlaintext()
                .build();

        assertNotNull(channel);

        lifecycle.stop();
        assertFalse(lifecycle.isRunning());

        channel.shutdownNow();
        channel.awaitTermination(3, TimeUnit.SECONDS);
    }

    @Test
    @DisplayName("SmartLifecycle phase and startup attributes")
    void testPhaseAndAutoStartup() {
        GrpcServerLifecycle lifecycle = new GrpcServerLifecycle(null);
        assertTrue(lifecycle.isAutoStartup());
        assertEquals(Integer.MAX_VALUE - 100, lifecycle.getPhase());
    }
}
