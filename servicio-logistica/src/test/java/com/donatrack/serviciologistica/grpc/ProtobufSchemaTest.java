package com.donatrack.serviciologistica.grpc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.donatrack.logistica.grpc.CamionTrackingProto;
import com.donatrack.logistica.grpc.CamionTrackingServiceGrpc;
import com.donatrack.logistica.grpc.CamionUbicacionRequest;
import com.donatrack.logistica.grpc.CoordenadaCamionResponse;
import com.donatrack.logistica.grpc.DashboardRequest;
import com.donatrack.logistica.grpc.DashboardResponse;
import com.donatrack.logistica.grpc.SeguimientoCamionesRequest;
import com.google.protobuf.Descriptors;
import com.google.protobuf.InvalidProtocolBufferException;
import io.grpc.MethodDescriptor;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class ProtobufSchemaTest {

  @Nested
  @DisplayName("CoordenadaCamionResponse Tests")
  class CoordenadaCamionResponseTests {

    @Test
    @DisplayName("Debe serializar y deserializar CoordenadaCamionResponse correctamente")
    void debeSerializarYDeserializarCoordenadaCamionResponse() throws InvalidProtocolBufferException {
      String camionId = "6520a0000000000000000001";
      double latitud = -34.6037;
      double longitud = -58.3816;
      String patente = "AB 123 CD";
      String timestamp = "2026-11-05T15:30:00";

      CoordenadaCamionResponse original = CoordenadaCamionResponse.newBuilder()
          .setCamionId(camionId)
          .setLatitud(latitud)
          .setLongitud(longitud)
          .setPatente(patente)
          .setTimestamp(timestamp)
          .build();

      byte[] bytes = original.toByteArray();
      assertThat(bytes).isNotEmpty();

      CoordenadaCamionResponse deserializado = CoordenadaCamionResponse.parseFrom(bytes);

      assertThat(deserializado.getCamionId()).isEqualTo(camionId);
      assertThat(deserializado.getLatitud()).isEqualTo(latitud);
      assertThat(deserializado.getLongitud()).isEqualTo(longitud);
      assertThat(deserializado.getPatente()).isEqualTo(patente);
      assertThat(deserializado.getTimestamp()).isEqualTo(timestamp);
      assertThat(deserializado).isEqualTo(original);
    }

    @Test
    @DisplayName("Debe manejar valores por defecto de CoordenadaCamionResponse")
    void debeManejarValoresPorDefecto() throws InvalidProtocolBufferException {
      CoordenadaCamionResponse porDefecto = CoordenadaCamionResponse.getDefaultInstance();

      byte[] bytes = porDefecto.toByteArray();
      CoordenadaCamionResponse deserializado = CoordenadaCamionResponse.parseFrom(bytes);

      assertThat(deserializado.getCamionId()).isEmpty();
      assertThat(deserializado.getLatitud()).isZero();
      assertThat(deserializado.getLongitud()).isZero();
      assertThat(deserializado.getPatente()).isEmpty();
      assertThat(deserializado.getTimestamp()).isEmpty();
    }

    @Test
    @DisplayName("Debe fallar al deserializar bytes corruptos")
    void debeFallarConBytesCorruptos() {
      byte[] corruptBytes = new byte[] {0x08, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF};

      assertThatThrownBy(() -> CoordenadaCamionResponse.parseFrom(corruptBytes))
          .isInstanceOf(InvalidProtocolBufferException.class);
    }
  }

  @Nested
  @DisplayName("SeguimientoCamionesRequest Tests")
  class SeguimientoCamionesRequestTests {

    @Test
    @DisplayName("Debe soportar solicitud con camionId especificado")
    void debeSoportarCamionIdEspecifico() throws InvalidProtocolBufferException {
      String camionId = "6520a0000000000000000042";
      SeguimientoCamionesRequest request = SeguimientoCamionesRequest.newBuilder()
          .setCamionId(camionId)
          .build();

      byte[] bytes = request.toByteArray();
      SeguimientoCamionesRequest parsed = SeguimientoCamionesRequest.parseFrom(bytes);

      assertThat(parsed.getCamionId()).isEqualTo(camionId);
    }

    @Test
    @DisplayName("Debe soportar solicitud wildcard con camionId vacío para todos los camiones")
    void debeSoportarWildcardCamionIdVacio() throws InvalidProtocolBufferException {
      SeguimientoCamionesRequest request = SeguimientoCamionesRequest.newBuilder().build();

      byte[] bytes = request.toByteArray();
      SeguimientoCamionesRequest parsed = SeguimientoCamionesRequest.parseFrom(bytes);

      assertThat(parsed.getCamionId()).isEmpty();
    }
  }

  @Nested
  @DisplayName("CamionUbicacionRequest Tests")
  class CamionUbicacionRequestTests {

    @Test
    @DisplayName("Debe serializar y deserializar CamionUbicacionRequest")
    void debeSerializarYDeserializarCamionUbicacionRequest() throws InvalidProtocolBufferException {
      String camionId = "6520a0000000000000000099";
      CamionUbicacionRequest request = CamionUbicacionRequest.newBuilder()
          .setCamionId(camionId)
          .build();

      byte[] bytes = request.toByteArray();
      CamionUbicacionRequest parsed = CamionUbicacionRequest.parseFrom(bytes);

      assertThat(parsed.getCamionId()).isEqualTo(camionId);
      assertThat(parsed).isEqualTo(request);
    }
  }

  @Nested
  @DisplayName("Dashboard Messages Tests")
  class DashboardMessagesTests {

    @Test
    @DisplayName("Debe serializar y deserializar DashboardRequest vacía")
    void debeSerializarDashboardRequestVacia() throws InvalidProtocolBufferException {
      DashboardRequest request = DashboardRequest.newBuilder().build();

      byte[] bytes = request.toByteArray();
      DashboardRequest parsed = DashboardRequest.parseFrom(bytes);

      assertThat(parsed).isEqualTo(request);
    }

    @Test
    @DisplayName("Debe serializar y deserializar DashboardResponse con lista repetida de coordenadas")
    void debeSerializarDashboardResponseConMultiplesCoordenadas()
        throws InvalidProtocolBufferException {
      CoordenadaCamionResponse c1 = CoordenadaCamionResponse.newBuilder()
          .setCamionId("6520a0000000000000000001")
          .setLatitud(-34.6037)
          .setLongitud(-58.3816)
          .setPatente("AA 111 BB")
          .setTimestamp("2026-11-05T12:00:00")
          .build();

      CoordenadaCamionResponse c2 = CoordenadaCamionResponse.newBuilder()
          .setCamionId("6520a0000000000000000002")
          .setLatitud(-34.5800)
          .setLongitud(-58.4000)
          .setPatente("CC 222 DD")
          .setTimestamp("2026-11-05T12:05:00")
          .build();

      DashboardResponse response = DashboardResponse.newBuilder()
          .addUbicaciones(c1)
          .addUbicaciones(c2)
          .build();

      byte[] bytes = response.toByteArray();
      DashboardResponse parsed = DashboardResponse.parseFrom(bytes);

      assertThat(parsed.getUbicacionesCount()).isEqualTo(2);
      assertThat(parsed.getUbicacionesList()).containsExactly(c1, c2);
      assertThat(parsed.getUbicaciones(0).getPatente()).isEqualTo("AA 111 BB");
      assertThat(parsed.getUbicaciones(1).getPatente()).isEqualTo("CC 222 DD");
    }
  }

  @Nested
  @DisplayName("gRPC Service Descriptor & Schema Contract Integrity")
  class ServiceDescriptorTests {

    @Test
    @DisplayName("SERVICE_NAME debe coincidir con el mapping del API Gateway")
    void serviceNameDebeCoincidirConGateway() {
      assertThat(CamionTrackingServiceGrpc.SERVICE_NAME)
          .isEqualTo("com.donatrack.logistica.grpc.CamionTrackingService");
    }

    @Test
    @DisplayName("SeguirCamiones debe ser SERVER_STREAMING")
    void seguirCamionesDebeSerServerStreaming() {
      MethodDescriptor<SeguimientoCamionesRequest, CoordenadaCamionResponse> method =
          CamionTrackingServiceGrpc.getSeguirCamionesMethod();

      assertThat(method.getType()).isEqualTo(MethodDescriptor.MethodType.SERVER_STREAMING);
      assertThat(method.getFullMethodName())
          .isEqualTo("com.donatrack.logistica.grpc.CamionTrackingService/SeguirCamiones");
    }

    @Test
    @DisplayName("ObtenerUltimaUbicacion debe ser UNARY")
    void obtenerUltimaUbicacionDebeSerUnary() {
      MethodDescriptor<CamionUbicacionRequest, CoordenadaCamionResponse> method =
          CamionTrackingServiceGrpc.getObtenerUltimaUbicacionMethod();

      assertThat(method.getType()).isEqualTo(MethodDescriptor.MethodType.UNARY);
      assertThat(method.getFullMethodName())
          .isEqualTo("com.donatrack.logistica.grpc.CamionTrackingService/ObtenerUltimaUbicacion");
    }

    @Test
    @DisplayName("ObtenerDashboardUbicaciones debe ser UNARY")
    void obtenerDashboardUbicacionesDebeSerUnary() {
      MethodDescriptor<DashboardRequest, DashboardResponse> method =
          CamionTrackingServiceGrpc.getObtenerDashboardUbicacionesMethod();

      assertThat(method.getType()).isEqualTo(MethodDescriptor.MethodType.UNARY);
      assertThat(method.getFullMethodName())
          .isEqualTo("com.donatrack.logistica.grpc.CamionTrackingService/ObtenerDashboardUbicaciones");
    }

    @Test
    @DisplayName("FileDescriptor del Protobuf debe contener el paquete y servicios esperados")
    void fileDescriptorDebeSerConsistente() {
      Descriptors.FileDescriptor fd = CamionTrackingProto.getDescriptor();

      assertThat(fd.getPackage()).isEqualTo("com.donatrack.logistica.grpc");
      List<Descriptors.ServiceDescriptor> services = fd.getServices();
      assertThat(services).hasSize(1);
      assertThat(services.getFirst().getName()).isEqualTo("CamionTrackingService");
      assertThat(services.getFirst().getMethods()).hasSize(3);
    }
  }
}
