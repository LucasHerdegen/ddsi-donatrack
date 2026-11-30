package com.donatrack.serviciologistica.grpc;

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
import io.grpc.StatusRuntimeException;
import io.grpc.stub.StreamObserver;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CamionTrackingServiceImplTest {

    @Mock
    private CamionRepository camionRepository;

    @Mock
    private CoordenadaRepository coordenadaRepository;

    private CamionStreamDispatcher streamDispatcher;
    private CamionTrackingServiceImpl service;

    @BeforeEach
    void setUp() {
        streamDispatcher = new CamionStreamDispatcher(camionRepository);
        service = new CamionTrackingServiceImpl(camionRepository, coordenadaRepository, streamDispatcher);
    }

    @Test
    @DisplayName("obtenerUltimaUbicacion returns cached location immediately")
    void testObtenerUltimaUbicacionCached() {
        String camionId = "671ff001a1b2c3d4e5f60001";
        CoordenadaCamionResponse cachedFrame = CoordenadaCamionResponse.newBuilder()
                .setCamionId(camionId)
                .setLatitud(-34.6037)
                .setLongitud(-58.3816)
                .setPatente("AE123CD")
                .setTimestamp("2026-11-05T12:00:00Z")
                .build();
        streamDispatcher.recordLatestLocation(cachedFrame);

        @SuppressWarnings("unchecked")
        StreamObserver<CoordenadaCamionResponse> observer = mock(StreamObserver.class);

        service.obtenerUltimaUbicacion(
                CamionUbicacionRequest.newBuilder().setCamionId(camionId).build(),
                observer
        );

        verify(observer).onNext(cachedFrame);
        verify(observer).onCompleted();
        verify(camionRepository, never()).getCamionPorId(any());
    }

    @Test
    @DisplayName("obtenerUltimaUbicacion falls back to database when cache misses")
    void testObtenerUltimaUbicacionDatabaseFallback() {
        String camionIdStr = "671ff001a1b2c3d4e5f60001";
        ObjectId camionId = new ObjectId(camionIdStr);

        Camion camion = new Camion(camionId, 10.0, 3.0, 5000.0, "AE123CD");
        Coordenada coord = new Coordenada(camionId, -34.6037, -58.3816);

        when(camionRepository.getCamionPorId(camionId)).thenReturn(camion);
        when(coordenadaRepository.getUltimaCoordenada(camionId)).thenReturn(coord);

        @SuppressWarnings("unchecked")
        StreamObserver<CoordenadaCamionResponse> observer = mock(StreamObserver.class);

        service.obtenerUltimaUbicacion(
                CamionUbicacionRequest.newBuilder().setCamionId(camionIdStr).build(),
                observer
        );

        ArgumentCaptor<CoordenadaCamionResponse> captor = ArgumentCaptor.forClass(CoordenadaCamionResponse.class);
        verify(observer).onNext(captor.capture());
        verify(observer).onCompleted();

        CoordenadaCamionResponse response = captor.getValue();
        assertEquals(camionIdStr, response.getCamionId());
        assertEquals("AE123CD", response.getPatente());
        assertEquals(-34.6037, response.getLatitud(), 1e-4);
        assertEquals(-58.3816, response.getLongitud(), 1e-4);
        assertTrue(response.getTimestamp().endsWith("Z") || response.getTimestamp().contains("T"));
    }

    @Test
    @DisplayName("obtenerUltimaUbicacion with empty camionId returns INVALID_ARGUMENT")
    void testObtenerUltimaUbicacionEmptyCamionId() {
        @SuppressWarnings("unchecked")
        StreamObserver<CoordenadaCamionResponse> observer = mock(StreamObserver.class);

        service.obtenerUltimaUbicacion(
                CamionUbicacionRequest.newBuilder().setCamionId("").build(),
                observer
        );

        ArgumentCaptor<Throwable> captor = ArgumentCaptor.forClass(Throwable.class);
        verify(observer).onError(captor.capture());
        assertTrue(captor.getValue() instanceof StatusRuntimeException);
        assertEquals(Status.Code.INVALID_ARGUMENT, ((StatusRuntimeException) captor.getValue()).getStatus().getCode());
    }

    @Test
    @DisplayName("obtenerUltimaUbicacion with malformed hex ObjectId returns INVALID_ARGUMENT")
    void testObtenerUltimaUbicacionMalformedObjectId() {
        @SuppressWarnings("unchecked")
        StreamObserver<CoordenadaCamionResponse> observer = mock(StreamObserver.class);

        service.obtenerUltimaUbicacion(
                CamionUbicacionRequest.newBuilder().setCamionId("invalid-id-not-hex").build(),
                observer
        );

        ArgumentCaptor<Throwable> captor = ArgumentCaptor.forClass(Throwable.class);
        verify(observer).onError(captor.capture());
        assertTrue(captor.getValue() instanceof StatusRuntimeException);
        assertEquals(Status.Code.INVALID_ARGUMENT, ((StatusRuntimeException) captor.getValue()).getStatus().getCode());
    }

    @Test
    @DisplayName("obtenerUltimaUbicacion with unknown truck returns NOT_FOUND")
    void testObtenerUltimaUbicacionUnknownTruck() {
        String camionIdStr = "000000000000000000000000";
        ObjectId camionId = new ObjectId(camionIdStr);
        when(camionRepository.getCamionPorId(camionId)).thenReturn(null);

        @SuppressWarnings("unchecked")
        StreamObserver<CoordenadaCamionResponse> observer = mock(StreamObserver.class);

        service.obtenerUltimaUbicacion(
                CamionUbicacionRequest.newBuilder().setCamionId(camionIdStr).build(),
                observer
        );

        ArgumentCaptor<Throwable> captor = ArgumentCaptor.forClass(Throwable.class);
        verify(observer).onError(captor.capture());
        assertTrue(captor.getValue() instanceof StatusRuntimeException);
        assertEquals(Status.Code.NOT_FOUND, ((StatusRuntimeException) captor.getValue()).getStatus().getCode());
    }

    @Test
    @DisplayName("obtenerUltimaUbicacion with truck having no coordinates returns NOT_FOUND")
    void testObtenerUltimaUbicacionNoCoordinates() {
        String camionIdStr = "671ff001a1b2c3d4e5f60001";
        ObjectId camionId = new ObjectId(camionIdStr);
        Camion camion = new Camion(camionId, 10.0, 3.0, 5000.0, "AE123CD");

        when(camionRepository.getCamionPorId(camionId)).thenReturn(camion);
        when(coordenadaRepository.getUltimaCoordenada(camionId)).thenReturn(null);

        @SuppressWarnings("unchecked")
        StreamObserver<CoordenadaCamionResponse> observer = mock(StreamObserver.class);

        service.obtenerUltimaUbicacion(
                CamionUbicacionRequest.newBuilder().setCamionId(camionIdStr).build(),
                observer
        );

        ArgumentCaptor<Throwable> captor = ArgumentCaptor.forClass(Throwable.class);
        verify(observer).onError(captor.capture());
        assertTrue(captor.getValue() instanceof StatusRuntimeException);
        assertEquals(Status.Code.NOT_FOUND, ((StatusRuntimeException) captor.getValue()).getStatus().getCode());
    }

    @Test
    @DisplayName("obtenerDashboardUbicaciones on empty fleet returns empty list without NPE")
    void testObtenerDashboardUbicacionesEmptyFleet() {
        when(camionRepository.getCamiones()).thenReturn(Collections.emptyList());

        @SuppressWarnings("unchecked")
        StreamObserver<DashboardResponse> observer = mock(StreamObserver.class);

        service.obtenerDashboardUbicaciones(DashboardRequest.newBuilder().build(), observer);

        ArgumentCaptor<DashboardResponse> captor = ArgumentCaptor.forClass(DashboardResponse.class);
        verify(observer).onNext(captor.capture());
        verify(observer).onCompleted();

        DashboardResponse response = captor.getValue();
        assertNotNull(response);
        assertEquals(0, response.getUbicacionesCount());
    }

    @Test
    @DisplayName("obtenerDashboardUbicaciones returns all fleet members with locations")
    void testObtenerDashboardUbicacionesWithFleet() {
        ObjectId id1 = new ObjectId("671ff001a1b2c3d4e5f60001");
        ObjectId id2 = new ObjectId("671ff001a1b2c3d4e5f60002");

        Camion c1 = new Camion(id1, 10.0, 3.0, 5000.0, "AE123CD");
        Camion c2 = new Camion(id2, 12.0, 3.2, 6000.0, "AF456GH");

        when(camionRepository.getCamiones()).thenReturn(List.of(c1, c2));
        when(coordenadaRepository.getUltimaCoordenada(id1)).thenReturn(new Coordenada(id1, -34.6037, -58.3816));
        when(coordenadaRepository.getUltimaCoordenada(id2)).thenReturn(new Coordenada(id2, -34.5885, -58.3974));

        @SuppressWarnings("unchecked")
        StreamObserver<DashboardResponse> observer = mock(StreamObserver.class);

        service.obtenerDashboardUbicaciones(DashboardRequest.newBuilder().build(), observer);

        ArgumentCaptor<DashboardResponse> captor = ArgumentCaptor.forClass(DashboardResponse.class);
        verify(observer).onNext(captor.capture());
        verify(observer).onCompleted();

        DashboardResponse response = captor.getValue();
        assertNotNull(response);
        assertEquals(2, response.getUbicacionesCount());
    }

    @Test
    @DisplayName("seguirCamiones registers subscriber in dispatcher")
    void testSeguirCamionesRegistersSubscriber() {
        @SuppressWarnings("unchecked")
        StreamObserver<CoordenadaCamionResponse> observer = mock(StreamObserver.class);

        assertEquals(0, streamDispatcher.getCantidadSubscriptores());

        service.seguirCamiones(
                SeguimientoCamionesRequest.newBuilder().setCamionId("671ff001a1b2c3d4e5f60001").build(),
                observer
        );

        assertEquals(1, streamDispatcher.getCantidadSubscriptores());
    }

    @Test
    @DisplayName("formatUtcTimestamp convierte LocalDateTime usando ZoneId del sistema hacia UTC")
    void testFormatUtcTimestampUsaZonaDelSistema() {
        LocalDateTime local = LocalDateTime.of(2026, 11, 23, 17, 30, 0);
        String esperado = local.atZone(ZoneId.systemDefault()).toInstant().toString();

        assertEquals(esperado, CamionStreamDispatcher.formatUtcTimestamp(local));
    }
}
