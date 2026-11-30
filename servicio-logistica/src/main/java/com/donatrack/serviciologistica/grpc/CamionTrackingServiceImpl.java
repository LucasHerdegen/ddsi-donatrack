package com.donatrack.serviciologistica.grpc;

import com.donatrack.logistica.grpc.CamionTrackingServiceGrpc;
import com.donatrack.logistica.grpc.CamionUbicacionRequest;
import com.donatrack.logistica.grpc.CoordenadaCamionResponse;
import com.donatrack.logistica.grpc.DashboardRequest;
import com.donatrack.logistica.grpc.DashboardResponse;
import com.donatrack.logistica.grpc.SeguimientoCamionesRequest;
import com.donatrack.serviciologistica.domain.transportes.Camion;
import com.donatrack.serviciologistica.domain.transportes.Coordenada;
import com.donatrack.serviciologistica.repositories.CamionRepository;
import com.donatrack.serviciologistica.repositories.CoordenadaRepository;
import io.grpc.Status;
import io.grpc.stub.ServerCallStreamObserver;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Implementation of CamionTrackingService gRPC service.
 * Handles server-streaming telemetry and unary queries for truck coordinates.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@edu.umd.cs.findbugs.annotations.SuppressFBWarnings({"EI_EXPOSE_REP", "EI_EXPOSE_REP2"})
public class CamionTrackingServiceImpl extends CamionTrackingServiceGrpc.CamionTrackingServiceImplBase {

    private final CamionRepository camionRepository;
    private final CoordenadaRepository coordenadaRepository;
    private final CamionStreamDispatcher streamDispatcher;

    @Override
    public void seguirCamiones(SeguimientoCamionesRequest request, StreamObserver<CoordenadaCamionResponse> responseObserver) {
        String filter = request != null ? request.getCamionId() : null;
        log.info("Client subscribed to SeguirCamiones [filter='{}']", filter);

        CamionStreamDispatcher.CamionSubscription subscription =
                streamDispatcher.registrarSubscriptor(filter, responseObserver);

        if (responseObserver instanceof ServerCallStreamObserver<?> serverObserver) {
            serverObserver.setOnCancelHandler(() -> {
                log.info("gRPC stream cancelled by client [filter='{}']", filter);
                streamDispatcher.removerSubscriptor(subscription);
            });
        }
    }

    @Override
    public void obtenerUltimaUbicacion(CamionUbicacionRequest request,
                                       StreamObserver<CoordenadaCamionResponse> responseObserver) {
        String camionIdStr = request != null ? request.getCamionId() : null;

        // 1. Validation
        if (camionIdStr == null || camionIdStr.trim().isEmpty()) {
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription("camionId es requerido")
                    .asRuntimeException());
            return;
        }

        camionIdStr = camionIdStr.trim();
        if (!ObjectId.isValid(camionIdStr)) {
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription("camionId debe ser un ObjectId hexadecimal de 24 caracteres: " + camionIdStr)
                    .asRuntimeException());
            return;
        }

        // 2. In-memory cache check (sub-millisecond)
        CoordenadaCamionResponse cached = streamDispatcher.getLatestCached(camionIdStr);
        if (cached != null) {
            responseObserver.onNext(cached);
            responseObserver.onCompleted();
            return;
        }

        // 3. Database query fallback
        ObjectId camionId = new ObjectId(camionIdStr);
        Camion camion = camionRepository.getCamionPorId(camionId);
        if (camion == null) {
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription("Camión no encontrado con ID: " + camionIdStr)
                    .asRuntimeException());
            return;
        }

        Coordenada coord = coordenadaRepository.getUltimaCoordenada(camionId);
        if (coord == null) {
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription("No se registraron coordenadas para el camión: " + camionIdStr)
                    .asRuntimeException());
            return;
        }

        // 4. Sanitize and build response
        double latitud = CoordinateSanitizer.sanitizeLatitud(coord.getLatitud());
        double longitud = CoordinateSanitizer.sanitizeLongitud(coord.getLongitud());
        String patente = camion.getPatente() != null ? camion.getPatente() : "";
        String timestamp = CamionStreamDispatcher.formatUtcTimestamp(coord.getTimestamp());

        CoordenadaCamionResponse response = CoordenadaCamionResponse.newBuilder()
                .setCamionId(camionIdStr)
                .setLatitud(latitud)
                .setLongitud(longitud)
                .setPatente(patente)
                .setTimestamp(timestamp)
                .build();

        streamDispatcher.recordLatestLocation(response);

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void obtenerDashboardUbicaciones(DashboardRequest request,
                                           StreamObserver<DashboardResponse> responseObserver) {
        DashboardResponse.Builder builder = DashboardResponse.newBuilder();

        List<Camion> camiones = camionRepository.getCamiones();
        if (camiones == null || camiones.isEmpty()) {
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
            return;
        }

        for (Camion camion : camiones) {
            if (camion == null || camion.getId() == null) {
                continue;
            }
            String camionIdStr = camion.getId().toHexString();

            CoordenadaCamionResponse cached = streamDispatcher.getLatestCached(camionIdStr);
            if (cached != null) {
                builder.addUbicaciones(cached);
                continue;
            }

            // Fallback to database
            Coordenada coord = coordenadaRepository.getUltimaCoordenada(camion.getId());
            if (coord != null && CoordinateSanitizer.isValid(coord.getLatitud(), coord.getLongitud())) {
                double latitud = CoordinateSanitizer.sanitizeLatitud(coord.getLatitud());
                double longitud = CoordinateSanitizer.sanitizeLongitud(coord.getLongitud());
                String patente = camion.getPatente() != null ? camion.getPatente() : "";
                String timestamp = CamionStreamDispatcher.formatUtcTimestamp(coord.getTimestamp());

                CoordenadaCamionResponse response = CoordenadaCamionResponse.newBuilder()
                        .setCamionId(camionIdStr)
                        .setLatitud(latitud)
                        .setLongitud(longitud)
                        .setPatente(patente)
                        .setTimestamp(timestamp)
                        .build();

                streamDispatcher.recordLatestLocation(response);
                builder.addUbicaciones(response);
            }
        }

        responseObserver.onNext(builder.build());
        responseObserver.onCompleted();
    }

    public String getPatente(String camionIdStr) {
        if (camionIdStr == null || !ObjectId.isValid(camionIdStr)) {
            return "";
        }
        return streamDispatcher.obtenerPatente(new ObjectId(camionIdStr), camionIdStr);
    }

    public void recordLatestLocation(CoordenadaCamionResponse response) {
        streamDispatcher.recordLatestLocation(response);
    }
}
