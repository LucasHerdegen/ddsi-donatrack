package com.donatrack.serviciologistica.grpc;

import com.donatrack.logistica.grpc.CoordenadaCamionResponse;
import com.donatrack.serviciologistica.domain.transportes.Camion;
import com.donatrack.serviciologistica.repositories.CamionRepository;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.stub.ServerCallStreamObserver;
import io.grpc.stub.StreamObserver;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Thread-safe telemetry streaming broadcaster and subscriber registry.
 * Manages active gRPC streaming subscriptions, serializes emissions per subscriber,
 * caches latest coordinates and license plates, and handles client disconnections cleanly.
 */
@Slf4j
@Component
@SuppressFBWarnings({"EI_EXPOSE_REP", "EI_EXPOSE_REP2"})
public class CamionStreamDispatcher {

    private final CamionRepository camionRepository;
    private final CopyOnWriteArrayList<CamionSubscription> subscriptions = new CopyOnWriteArrayList<>();
    private final Map<String, String> patenteCache = new ConcurrentHashMap<>();
    private final Map<String, CoordenadaCamionResponse> latestLocations = new ConcurrentHashMap<>();

    public CamionStreamDispatcher(@Autowired(required = false) CamionRepository camionRepository) {
        this.camionRepository = camionRepository;
    }

    /**
     * Registers a new client streaming subscription.
     *
     * @param camionIdFilter optional truck ID filter. If null, empty, or whitespace, all trucks are streamed.
     * @param observer       client response observer
     * @return the created subscription instance
     */
    public CamionSubscription registrarSubscriptor(String camionIdFilter, StreamObserver<CoordenadaCamionResponse> observer) {
        CamionSubscription subscription = new CamionSubscription(camionIdFilter, observer);
        subscriptions.add(subscription);
        log.info("Registered gRPC subscriber [filter='{}']. Total active: {}",
                subscription.getCamionIdFilter(), subscriptions.size());
        return subscription;
    }

    /**
     * Unregisters and cancels a client streaming subscription.
     *
     * @param subscription subscription to remove
     */
    public void removerSubscriptor(CamionSubscription subscription) {
        if (subscription != null) {
            subscription.cancel();
            boolean removed = subscriptions.remove(subscription);
            if (removed) {
                log.info("Unregistered gRPC subscriber [filter='{}']. Total active: {}",
                        subscription.getCamionIdFilter(), subscriptions.size());
            }
        }
    }

    /**
     * Publishes a raw coordinate update received from RabbitMQ ingress.
     * Validates boundaries, resolves license plate, builds response with ISO-8601 UTC timestamp,
     * updates snapshot cache, and broadcasts to matching subscribers.
     */
    public void publicarCoordenada(ObjectId camionId, double latitud, double longitud, LocalDateTime timestamp) {
        if (camionId == null) {
            log.warn("Ignored coordinate with null camionId");
            return;
        }

        if (!CoordinateSanitizer.isValid(latitud, longitud)) {
            log.warn("Ignored invalid coordinate boundaries: lat={}, lng={} for truck={}", latitud, longitud, camionId);
            return;
        }

        String camionIdStr = camionId.toHexString();
        String patente = obtenerPatente(camionId, camionIdStr);
        String timestampStr = formatUtcTimestamp(timestamp);

        CoordenadaCamionResponse response = CoordenadaCamionResponse.newBuilder()
                .setCamionId(camionIdStr)
                .setLatitud(latitud)
                .setLongitud(longitud)
                .setPatente(patente != null ? patente : "")
                .setTimestamp(timestampStr)
                .build();

        recordLatestLocation(response);

        for (CamionSubscription sub : subscriptions) {
            sub.emit(response, this::removerSubscriptor);
        }
    }

    /**
     * Broadcasts a pre-built CoordenadaCamionResponse frame to all matching subscribers.
     */
    public void broadcast(CoordenadaCamionResponse response) {
        if (response == null) {
            return;
        }
        recordLatestLocation(response);
        for (CamionSubscription sub : subscriptions) {
            sub.emit(response, this::removerSubscriptor);
        }
    }

    /**
     * Records the latest known location and caches the license plate.
     */
    public void recordLatestLocation(CoordenadaCamionResponse response) {
        if (response != null && !response.getCamionId().isEmpty()) {
            latestLocations.put(response.getCamionId(), response);
            if (response.getPatente() != null && !response.getPatente().isEmpty()) {
                patenteCache.put(response.getCamionId(), response.getPatente());
            }
        }
    }

    /**
     * Retrieves the latest cached location snapshot for a given truck ID.
     */
    public CoordenadaCamionResponse getLatestCached(String camionId) {
        if (camionId == null) {
            return null;
        }
        return latestLocations.get(camionId);
    }

    /**
     * Retrieves all cached location snapshots for dashboard queries.
     */
    public List<CoordenadaCamionResponse> getDashboardCached() {
        return new ArrayList<>(latestLocations.values());
    }

    /**
     * Returns the active subscriber count.
     */
    public int getCantidadSubscriptores() {
        return subscriptions.size();
    }

    /**
     * Clears all active subscriptions (used during shutdown or tests).
     */
    public void clearAllSubscribers() {
        for (CamionSubscription sub : subscriptions) {
            sub.cancel();
        }
        subscriptions.clear();
    }

    /**
     * Clears in-memory caches (for testing).
     */
    public void clearCache() {
        latestLocations.clear();
        patenteCache.clear();
    }

    /**
     * Resolves license plate from cache, falling back to database query.
     */
    public String obtenerPatente(ObjectId camionId, String camionIdStr) {
        if (camionIdStr == null || camionIdStr.isEmpty()) {
            return "";
        }
        return patenteCache.computeIfAbsent(camionIdStr, id -> {
            try {
                if (camionRepository != null && camionId != null) {
                    Camion camion = camionRepository.getCamionPorId(camionId);
                    if (camion != null && camion.getPatente() != null) {
                        return camion.getPatente();
                    }
                }
            } catch (Exception e) {
                log.warn("Could not retrieve license plate for camionId={}: {}", camionIdStr, e.getMessage());
            }
            return "";
        });
    }

    /**
     * Manually records a license plate in cache.
     */
    public void recordPatente(String camionIdStr, String patente) {
        if (camionIdStr != null && patente != null) {
            patenteCache.put(camionIdStr, patente);
        }
    }

    /**
     * Formats a timestamp into ISO-8601 UTC format with Z suffix.
     */
    public static String formatUtcTimestamp(LocalDateTime timestamp) {
        if (timestamp == null) {
            return Instant.now().toString();
        }
        return timestamp.atZone(ZoneId.systemDefault()).toInstant().toString();
    }

    /**
     * Internal representation of an active client subscription.
     */
    public static class CamionSubscription {
        private final String camionIdFilter;
        private final StreamObserver<CoordenadaCamionResponse> observer;
        private final Object sendLock = new Object();
        private final AtomicBoolean active = new AtomicBoolean(true);

        public CamionSubscription(String camionIdFilter, StreamObserver<CoordenadaCamionResponse> observer) {
            this.camionIdFilter = (camionIdFilter == null || camionIdFilter.trim().isEmpty())
                    ? null
                    : camionIdFilter.trim();
            this.observer = observer;
        }

        public String getCamionIdFilter() {
            return camionIdFilter;
        }

        public boolean matches(String camionId) {
            if (!active.get()) return false;
            if (camionIdFilter == null) return true;
            return camionIdFilter.equals(camionId);
        }

        public void cancel() {
            active.set(false);
        }

        public boolean isCancelled() {
            if (!active.get()) return true;
            if (observer instanceof ServerCallStreamObserver<?> serverObserver) {
                return serverObserver.isCancelled();
            }
            return false;
        }

        public void emit(CoordenadaCamionResponse frame, Consumer<CamionSubscription> onDisconnect) {
            if (!matches(frame.getCamionId())) {
                return;
            }

            if (isCancelled()) {
                cancel();
                onDisconnect.accept(this);
                return;
            }

            synchronized (sendLock) {
                if (isCancelled()) {
                    cancel();
                    onDisconnect.accept(this);
                    return;
                }
                try {
                    observer.onNext(frame);
                } catch (StatusRuntimeException e) {
                    cancel();
                    if (e.getStatus().getCode() == Status.Code.CANCELLED) {
                        log.debug("gRPC client cancelled stream: {}", e.getMessage());
                    } else {
                        log.warn("gRPC StatusRuntimeException during frame dispatch: {}", e.getMessage());
                    }
                    onDisconnect.accept(this);
                } catch (Exception e) {
                    cancel();
                    log.error("Unexpected error delivering frame to subscriber: {}", e.getMessage(), e);
                    onDisconnect.accept(this);
                }
            }
        }
    }
}
