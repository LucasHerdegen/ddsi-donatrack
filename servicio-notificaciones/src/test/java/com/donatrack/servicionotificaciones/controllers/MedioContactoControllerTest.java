package com.donatrack.servicionotificaciones.controllers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.donatrack.servicionotificaciones.domain.TipoContacto;
import com.donatrack.servicionotificaciones.dto.medios.GetMediosRequest;
import com.donatrack.servicionotificaciones.dto.medios.MedioContactoRequest;
import com.donatrack.servicionotificaciones.dto.medios.MedioContactoResponse;
import com.donatrack.servicionotificaciones.service.interfaces.MediosContactoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(MediosContactoController.class)
class MedioContactoControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private MediosContactoService mediosContactoService;

  @Autowired
  private ObjectMapper mapper;

  @Value("${jwt.secret}")
  private String jwtSecret;

  private String crearToken(Long id, String rol) {
    var key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
    return Jwts.builder()
        .claim("id", id)
        .claim("username", "test")
        .claim("rol", rol)
        .subject(id.toString())
        .signWith(key)
        .compact();
  }

  @Test
  @DisplayName("POST /usuarios/medios sin token -> 401 y de otro usuario -> 403")
  void postUsuarioMedioContactoSeguridad() throws Exception {
    MedioContactoRequest medioContactoRequest =
        new MedioContactoRequest(3L, "+549112526332", TipoContacto.EMAIL, false);
    String json = mapper.writeValueAsString(medioContactoRequest);

    this.mockMvc.perform(post("/api/notificaciones/usuarios/medios")
            .contentType(MediaType.APPLICATION_JSON)
            .content(json))
        .andExpect(status().isUnauthorized());

    this.mockMvc.perform(post("/api/notificaciones/usuarios/medios")
            .header("Authorization", "Bearer " + crearToken(5L, "DONANTE"))
            .contentType(MediaType.APPLICATION_JSON)
            .content(json))
        .andExpect(status().isForbidden());

    verify(this.mediosContactoService, never()).crear(any());
  }

  @Test
  @DisplayName("POST /usuarios/medios con titular crea medio de contacto")
  void postUsuarioMedioContacto() throws Exception {
    String medio = "+549112526332";
    TipoContacto tipo = TipoContacto.EMAIL;
    boolean predeterminado = false;

    MedioContactoRequest medioContactoRequest =
        new MedioContactoRequest(3L, medio, tipo, predeterminado);
    MedioContactoResponse medioContactoResponse =
        new MedioContactoResponse(medio, tipo, predeterminado);

    Mockito.when(this.mediosContactoService.crear(medioContactoRequest))
        .thenReturn(medioContactoResponse);

    this.mockMvc.perform(
            post("/api/notificaciones/usuarios/medios")
                .header("Authorization", "Bearer " + crearToken(3L, "DONANTE"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(medioContactoRequest)))
        .andExpect(status().isCreated())
        .andExpect(header().exists("Location"))
        .andExpect(jsonPath("$.medio").value(medioContactoResponse.medio()))
        .andExpect(jsonPath("$.tipo").value(medioContactoResponse.tipo().toString()))
        .andExpect(jsonPath("$.predeterminado").value(medioContactoResponse.predeterminado()));
  }

  @Test
  @DisplayName("GET /usuarios/medios con titular retorna lista y ajeno retorna 403")
  void getUsuarioMedioContacto() throws Exception {
    GetMediosRequest mediosRequest = new GetMediosRequest(1L);

    List<MedioContactoResponse> mediosResponse = new ArrayList<>();
    mediosResponse.add(new MedioContactoResponse("1234", TipoContacto.EMAIL, false));
    mediosResponse.add(new MedioContactoResponse("598298", TipoContacto.TELEFONO, true));

    Mockito.when(this.mediosContactoService.obtener(mediosRequest)).thenReturn(mediosResponse);

    this.mockMvc.perform(
            get("/api/notificaciones/usuarios/medios")
                .header("Authorization", "Bearer " + crearToken(5L, "DONANTE"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(this.mapper.writeValueAsString(mediosRequest)))
        .andExpect(status().isForbidden());

    this.mockMvc.perform(
            get("/api/notificaciones/usuarios/medios")
                .header("Authorization", "Bearer " + crearToken(1L, "DONANTE"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(this.mapper.writeValueAsString(mediosRequest)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(2));
  }
}
