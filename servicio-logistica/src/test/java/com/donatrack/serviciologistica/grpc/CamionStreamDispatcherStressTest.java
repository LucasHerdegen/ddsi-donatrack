package com.donatrack.serviciologistica.grpc;

import com.donatrack.logistica.grpc.CoordenadaCamionResponse;
import com.donatrack.serviciologistica.repositories.CamionRepository;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.stub.ServerCallStreamObserver;
import io.grpc.stub.StreamObserver;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.lenient;

/**
 * Adversarial Concurrency, Fanout, and Stress Test Suite for CamionStreamDispatcher.
 * Tests high-concurrency fanout, high-frequency burst dispatch, abrupt client disconnections,
 * filter isolation, and micro-degree coordinate precision roundtrip.
 */
@ExtendWith(MockitoExtension.class)
public class CamionStreamDispatcherStressTest {

    @Mock
    private CamionRepository camionRepository;

    private CamionStreamDispatcher dispatcher;
    private ExecutorService executor;

    @BeforeEach
    void setUp() {
        dispatcher = new CamionStreamDispatcher(camionRepository);
        executor = Executors.newFixedThreadPool(16);
    }

    @AfterEach
    void tearDown() {
        if (dispatcher != null) {
            dispatcher.clearAllSubscribers();
            dispatcher.clearCache();
        }
        if (executor != null) {
            executor.shutdownNow();
        }
    }

    /**
     * Adversarial Test 1: Concurrency & Multi-subscriber Fanout (10+ concurrent subscribers).
     * Simulates 20 concurrent subscribers receiving 100 broadcast frames published across 4 threads.
     * Asserts zero frame loss across all subscribers (2000 total deliveries).
     */
    @Test
    @Timeout(value = 10, unit = TimeUnit.SECONDS)
    @DisplayName("Stress: 20 concurrent subscribers receive 100 frames across 4 threads without frame loss")
    void testMultiSubscriberFanoutStress() throws InterruptedException {
        int subscriberCount = 20;
        int frameCount = 100;
        int producerThreads = 4;
        ObjectId truckId = new ObjectId("671ff001a1b2c3d4e5f60001");

        List<AdversarialObserver> observers = new ArrayList<>();
        for (int i = 0; i < subscriberCount; i++) {
            AdversarialObserver obs = new AdversarialObserver();
            observers.add(obs);
            dispatcher.registrarSubscriptor(null, obs);
        }

        assertEquals(subscriberCount, dispatcher.getCantidadSubscriptores());

        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch finishLatch = new CountDownLatch(producerThreads);
        int framesPerThread = frameCount / producerThreads;

        for (int t = 0; t < producerThreads; t++) {
            final int threadIdx = t;
            executor.submit(() -> {
                try {
                    startLatch.await();
                    for (int f = 0; f < framesPerThread; f++) {
                        int seq = threadIdx * framesPerThread + f;
                        dispatcher.publicarCoordenada(
                                truckId,
                                -34.6037 + (seq * 0.0001),
                                -58.3816 + (seq * 0.0001),
                                LocalDateTime.now()
                        );
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    finishLatch.countDown();
                }
            });
        }

        startLatch.countDown();
        assertTrue(finishLatch.await(5, TimeUnit.SECONDS), "Producers did not finish in time");

        // Verify each of the 20 subscribers received all 100 frames
        for (int i = 0; i < subscriberCount; i++) {
            AdversarialObserver obs = observers.get(i);
            assertEquals(frameCount, obs.getReceivedFrames().size(),
                    "Subscriber " + i + " lost frames! Received: " + obs.getReceivedFrames().size());
            assertNull(obs.getError(), "Subscriber " + i + " experienced an unexpected error");
        }
    }

    /**
     * Adversarial Test 2: High-Frequency Burst Dispatch & Monotonic Ordering.
     * Simulates 100 coordinate frames in rapid succession for a single truck.
     * Verifies strictly monotonic progression of coordinates and timestamps.
     */
    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    @DisplayName("Stress: 100 coordinate burst in rapid succession preserves ordering")
    void testHighFrequencyBurstDispatchOrdering() {
        int burstCount = 100;
        ObjectId truckId = new ObjectId("671ff001a1b2c3d4e5f60002");
        AdversarialObserver observer = new AdversarialObserver();
        dispatcher.registrarSubscriptor(truckId.toHexString(), observer);

        for (int i = 0; i < burstCount; i++) {
            dispatcher.publicarCoordenada(
                    truckId,
                    -34.600000 + (i * 0.000010),
                    -58.380000 + (i * 0.000010),
                    LocalDateTime.of(2026, 11, 5, 12, 0, 0).plusSeconds(i)
            );
        }

        List<CoordenadaCamionResponse> received = observer.getReceivedFrames();
        assertEquals(burstCount, received.size(), "All burst frames must be received");

        for (int i = 0; i < burstCount; i++) {
            CoordenadaCamionResponse frame = received.get(i);
            double expectedLat = -34.600000 + (i * 0.000010);
            double expectedLng = -58.380000 + (i * 0.000010);
            assertEquals(expectedLat, frame.getLatitud(), 1e-9, "Latitude ordering violated at frame " + i);
            assertEquals(expectedLng, frame.getLongitud(), 1e-9, "Longitude ordering violated at frame " + i);
            assertEquals(truckId.toHexString(), frame.getCamionId());
        }
    }

    /**
     * Adversarial Test 3: Abrupt Client Disconnections Midway During High-Frequency Streaming.
     * Simulates 20 subscribers; 10 throw StatusRuntimeException(CANCELLED) abruptly on frame #5.
     * Asserts that:
     * 1. Backend handles cancellation cleanly without crashes, deadlocks, or unhandled exceptions.
     * 2. Failed subscribers are removed from dispatcher registry (active drops from 20 to 10).
     * 3. The 10 remaining subscribers continue receiving all 50 frames uninterrupted.
     */
    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    @DisplayName("Stress: Abrupt client disconnection midway during burst cleans up cleanly")
    void testAbruptClientDisconnectionHandling() {
        int totalSubscribers = 20;
        int droppingSubscribers = 10;
        int totalFrames = 50;
        int dropAtFrame = 5;
        ObjectId truckId = new ObjectId("671ff001a1b2c3d4e5f60003");

        List<AdversarialObserver> observers = new ArrayList<>();
        for (int i = 0; i < totalSubscribers; i++) {
            boolean shouldDrop = (i < droppingSubscribers);
            AdversarialObserver obs = new AdversarialObserver(shouldDrop, dropAtFrame);
            observers.add(obs);
            dispatcher.registrarSubscriptor(null, obs);
        }

        assertEquals(totalSubscribers, dispatcher.getCantidadSubscriptores());

        for (int i = 0; i < totalFrames; i++) {
            dispatcher.publicarCoordenada(
                    truckId,
                    -34.5000 + (i * 0.001),
                    -58.4000 + (i * 0.001),
                    LocalDateTime.now()
            );
        }

        // Assert dropped subscribers were cleanly purged from registry
        assertEquals(totalSubscribers - droppingSubscribers, dispatcher.getCantidadSubscriptores(),
                "Cancelled subscribers must be automatically cleaned up from registry");

        // Assert surviving subscribers received all 50 frames
        for (int i = droppingSubscribers; i < totalSubscribers; i++) {
            AdversarialObserver surviving = observers.get(i);
            assertEquals(totalFrames, surviving.getReceivedFrames().size(),
                    "Surviving subscriber " + i + " must have received all frames without disruption");
        }

        // Assert dropped subscribers received at least dropAtFrame frames before cancelling
        for (int i = 0; i < droppingSubscribers; i++) {
            AdversarialObserver dropped = observers.get(i);
            assertEquals(dropAtFrame, dropped.getReceivedFrames().size(),
                    "Dropped subscriber " + i + " must have stopped receiving frames upon cancellation");
        }
    }

    /**
     * Adversarial Test 4: Filter Isolation and Non-Cross-Talk.
     * Tests filtering semantics:
     * - Sub A filters by Truck 1.
     * - Sub B filters by Truck 2.
     * - Sub C has null filter (all trucks).
     * - Sub D has whitespace filter "   " (all trucks).
     * - Sub E has leading/trailing whitespace filter "  <truck1_id>  ".
     */
    @Test
    @DisplayName("Stress: Filter isolation and whitespace tolerance across multiple trucks")
    void testFilteredStreamingIsolation() {
        ObjectId truck1 = new ObjectId("671ff001a1b2c3d4e5f60001");
        ObjectId truck2 = new ObjectId("671ff001a1b2c3d4e5f60002");
        ObjectId truck3 = new ObjectId("671ff001a1b2c3d4e5f60003");

        AdversarialObserver obsTruck1 = new AdversarialObserver();
        AdversarialObserver obsTruck2 = new AdversarialObserver();
        AdversarialObserver obsAllNull = new AdversarialObserver();
        AdversarialObserver obsAllWhitespace = new AdversarialObserver();
        AdversarialObserver obsTruck1Whitespace = new AdversarialObserver();

        dispatcher.registrarSubscriptor(truck1.toHexString(), obsTruck1);
        dispatcher.registrarSubscriptor(truck2.toHexString(), obsTruck2);
        dispatcher.registrarSubscriptor(null, obsAllNull);
        dispatcher.registrarSubscriptor("   ", obsAllWhitespace);
        dispatcher.registrarSubscriptor("  " + truck1.toHexString() + "  ", obsTruck1Whitespace);

        // Publish 10 frames of truck 1, 10 frames of truck 2, 10 frames of truck 3
        for (int i = 0; i < 10; i++) {
            dispatcher.publicarCoordenada(truck1, -34.60, -58.38, LocalDateTime.now());
            dispatcher.publicarCoordenada(truck2, -34.58, -58.39, LocalDateTime.now());
            dispatcher.publicarCoordenada(truck3, -34.57, -58.42, LocalDateTime.now());
        }

        // Sub 1: exactly 10 frames of truck 1
        assertEquals(10, obsTruck1.getReceivedFrames().size());
        assertTrue(obsTruck1.getReceivedFrames().stream().allMatch(f -> f.getCamionId().equals(truck1.toHexString())));

        // Sub 2: exactly 10 frames of truck 2
        assertEquals(10, obsTruck2.getReceivedFrames().size());
        assertTrue(obsTruck2.getReceivedFrames().stream().allMatch(f -> f.getCamionId().equals(truck2.toHexString())));

        // Sub 3 & 4: all 30 frames
        assertEquals(30, obsAllNull.getReceivedFrames().size());
        assertEquals(30, obsAllWhitespace.getReceivedFrames().size());

        // Sub 5: trimmed truck 1 filter receives exactly 10 frames
        assertEquals(10, obsTruck1Whitespace.getReceivedFrames().size());
        assertTrue(obsTruck1Whitespace.getReceivedFrames().stream().allMatch(f -> f.getCamionId().equals(truck1.toHexString())));
    }

    /**
     * Adversarial Test 5: Double Precision Roundtrip (WGS84 Micro-degrees).
     * Tests that micro-degree double coordinates (e.g. -34.60371234567, -58.38167890123)
     * maintain IEEE 754 bit-exact precision without degradation or truncation.
     */
    @Test
    @DisplayName("Precision: WGS84 micro-degrees roundtrip bit-exact preservation")
    void testCoordinatePrecisionRoundtrip() {
        ObjectId truckId = new ObjectId("671ff001a1b2c3d4e5f60001");
        AdversarialObserver obs = new AdversarialObserver();
        dispatcher.registrarSubscriptor(truckId.toHexString(), obs);

        double[] testLats = {
                -34.6037123456789,
                90.0,
                -90.0,
                0.0,
                -34.0000000000001,
                89.9999999999999
        };
        double[] testLngs = {
                -58.3816789012345,
                180.0,
                -180.0,
                0.0,
                -58.0000000000001,
                179.9999999999999
        };

        for (int i = 0; i < testLats.length; i++) {
            dispatcher.publicarCoordenada(truckId, testLats[i], testLngs[i], LocalDateTime.now());
        }

        List<CoordenadaCamionResponse> frames = obs.getReceivedFrames();
        assertEquals(testLats.length, frames.size());

        for (int i = 0; i < testLats.length; i++) {
            CoordenadaCamionResponse frame = frames.get(i);
            assertEquals(0, Double.compare(testLats[i], frame.getLatitud()),
                    "Latitude precision lost for index " + i + ": expected " + testLats[i] + " but got " + frame.getLatitud());
            assertEquals(0, Double.compare(testLngs[i], frame.getLongitud()),
                    "Longitude precision lost for index " + i + ": expected " + testLngs[i] + " but got " + frame.getLongitud());
        }
    }

    /**
     * Adversarial Test 6: Rejection of Adversarial Coordinates (NaN, Infinities, Out-of-bounds).
     * Verifies that invalid coordinates are rejected and neither emitted to subscribers nor stored in cache.
     */
    @Test
    @DisplayName("Adversarial: Non-finite and out-of-bounds coordinates are discarded")
    void testAdversarialCoordinatesDiscarded() {
        ObjectId truckId = new ObjectId("671ff001a1b2c3d4e5f60001");
        AdversarialObserver obs = new AdversarialObserver();
        dispatcher.registrarSubscriptor(null, obs);

        double[][] invalidPairs = {
                {Double.NaN, -58.38},
                {-34.60, Double.NaN},
                {Double.POSITIVE_INFINITY, -58.38},
                {-34.60, Double.NEGATIVE_INFINITY},
                {90.000001, -58.38},
                {-90.000001, -58.38},
                {-34.60, 180.000001},
                {-34.60, -180.000001}
        };

        for (double[] pair : invalidPairs) {
            dispatcher.publicarCoordenada(truckId, pair[0], pair[1], LocalDateTime.now());
        }

        assertEquals(0, obs.getReceivedFrames().size(), "Invalid coordinates must not be broadcast");
        assertNull(dispatcher.getLatestCached(truckId.toHexString()), "Invalid coordinates must not update cache");
    }

    /**
     * Test gRPC observer that tracks received frames and can simulate client drop.
     */
    private static class AdversarialObserver implements StreamObserver<CoordenadaCamionResponse> {
        private final List<CoordenadaCamionResponse> receivedFrames = Collections.synchronizedList(new ArrayList<>());
        private final boolean dropMidStream;
        private final int dropAtCount;
        private final AtomicInteger frameCounter = new AtomicInteger(0);
        private final AtomicReference<Throwable> error = new AtomicReference<>();
        private final AtomicBoolean completed = new AtomicBoolean(false);

        public AdversarialObserver() {
            this(false, -1);
        }

        public AdversarialObserver(boolean dropMidStream, int dropAtCount) {
            this.dropMidStream = dropMidStream;
            this.dropAtCount = dropAtCount;
        }

        @Override
        public void onNext(CoordenadaCamionResponse value) {
            int current = frameCounter.incrementAndGet();
            if (dropMidStream && current > dropAtCount) {
                throw new StatusRuntimeException(Status.CANCELLED.withDescription("Client disconnected abruptly"));
            }
            receivedFrames.add(value);
        }

        @Override
        public void onError(Throwable t) {
            error.set(t);
        }

        @Override
        public void onCompleted() {
            completed.set(true);
        }

        public List<CoordenadaCamionResponse> getReceivedFrames() {
            return receivedFrames;
        }

        public Throwable getError() {
            return error.get();
        }
    }
}
