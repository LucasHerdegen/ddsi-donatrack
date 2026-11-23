package com.donatrack.frontend.controllers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.forms.TipoCuenta;
import com.donatrack.frontend.services.AutenticacionService;
import com.donatrack.frontend.services.DonacionesService;
import com.donatrack.frontend.services.DonanteService;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private AutenticacionService autenticacionService;

  @MockitoBean
  private DonacionesService donacionesService;

  @MockitoBean
  private DonanteService donanteService;

  @Test
  @DisplayName("Registro por Admin: preserva la sesion admin y guarda sesion del nuevo usuario")
  void adminRegistraPersonaDonantePaso1PreservaSesionAdmin() throws Exception {
    MockHttpSession session = new MockHttpSession();
    SesionUsuario sesionAdmin = new SesionUsuario(1L, "admin", "ADMIN", "jwt-admin");
    session.setAttribute(AuthController.ATRIBUTO_SESION, sesionAdmin);

    SesionUsuario sesionNuevo = new SesionUsuario(50L, "donanteNuevo", "DONANTE", "jwt-nuevo");
    when(autenticacionService.registrar(
        "donanteNuevo", "donante@test.com", "Password123!", "DONANTE"))
        .thenReturn(sesionNuevo);

    MvcResult result = mockMvc.perform(post("/registro")
            .session(session)
            .param("username", "donanteNuevo")
            .param("email", "donante@test.com")
            .param("password", "Password123!")
            .param("confirmacionPassword", "Password123!")
            .param("tipoCuenta", "PERSONA_DONANTE"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/registro/perfil"))
        .andReturn();

    HttpSession resSession = result.getRequest().getSession();
    assertThat(resSession).isNotNull();
    assertThat(resSession.getAttribute(AuthController.ATRIBUTO_SESION)).isEqualTo(sesionAdmin);
    assertThat(resSession.getAttribute(AuthController.ATRIBUTO_SESION_ADMIN))
        .isEqualTo(sesionAdmin);
    assertThat(resSession.getAttribute(AuthController.ATRIBUTO_SESION_NUEVO_USUARIO))
        .isEqualTo(sesionNuevo);
    assertThat(resSession.getAttribute(AuthController.ATRIBUTO_REGISTRO))
        .isEqualTo(TipoCuenta.PERSONA_DONANTE);
  }

  @Test
  @DisplayName("Registro por Admin: perfil redirige a /donantes y restaura admin")
  void adminCompletaPerfilPersonaDonanteRedirigeHaciaDonantes() throws Exception {
    MockHttpSession session = new MockHttpSession();
    SesionUsuario sesionAdmin = new SesionUsuario(1L, "admin", "ADMIN", "jwt-admin");
    SesionUsuario sesionNuevo = new SesionUsuario(50L, "donanteNuevo", "DONANTE", "jwt-nuevo");

    session.setAttribute(AuthController.ATRIBUTO_SESION, sesionAdmin);
    session.setAttribute(AuthController.ATRIBUTO_SESION_ADMIN, sesionAdmin);
    session.setAttribute(AuthController.ATRIBUTO_SESION_NUEVO_USUARIO, sesionNuevo);
    session.setAttribute(AuthController.ATRIBUTO_REGISTRO, TipoCuenta.PERSONA_DONANTE);

    MvcResult result = mockMvc.perform(post("/registro/perfil/persona")
            .session(session)
            .param("nombre", "Carlos")
            .param("apellido", "Gomez")
            .param("fechaNacimiento", "1990-01-01")
            .param("documento", "35123456")
            .param("genero", "MASCULINO")
            .param("ubicacion.provincia", "CIUDAD_AUTONOMA_DE_BUENOS_AIRES")
            .param("ubicacion.ciudad", "CABA")
            .param("ubicacion.barrio", "Palermo")
            .param("ubicacion.calle", "Av. Santa Fe")
            .param("ubicacion.altura", "1234")
            .param("ubicacion.latitud", "-34.6037")
            .param("ubicacion.longitud", "-58.3816"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/donantes?seleccionadoId=50"))
        .andExpect(flash().attribute("mensajeExito",
            "Persona donante 'Carlos Gomez' registrada correctamente en el directorio."))
        .andReturn();

    verify(donacionesService).registrarPersonaDonante(any(), eq(sesionNuevo));

    HttpSession resSession = result.getRequest().getSession();
    assertThat(resSession).isNotNull();
    assertThat(resSession.getAttribute(AuthController.ATRIBUTO_SESION)).isEqualTo(sesionAdmin);
    assertThat(resSession.getAttribute(AuthController.ATRIBUTO_SESION_ADMIN)).isNull();
    assertThat(resSession.getAttribute(AuthController.ATRIBUTO_SESION_NUEVO_USUARIO)).isNull();
    assertThat(resSession.getAttribute(AuthController.ATRIBUTO_REGISTRO)).isNull();
  }

  @Test
  @DisplayName("Registro Anonimo: al completar perfil redirige a /home y queda logueado")
  void anonimoCompletaPerfilPersonaDonanteRedirigeHaciaHome() throws Exception {
    MockHttpSession session = new MockHttpSession();
    SesionUsuario sesionNuevo = new SesionUsuario(60L, "anonimo", "DONANTE", "jwt-anonimo");

    session.setAttribute(AuthController.ATRIBUTO_SESION, sesionNuevo);
    session.setAttribute(AuthController.ATRIBUTO_REGISTRO, TipoCuenta.PERSONA_DONANTE);

    MvcResult result = mockMvc.perform(post("/registro/perfil/persona")
            .session(session)
            .param("nombre", "Laura")
            .param("apellido", "Diaz")
            .param("fechaNacimiento", "1992-03-15")
            .param("documento", "36123456")
            .param("genero", "FEMENINO")
            .param("ubicacion.provincia", "CIUDAD_AUTONOMA_DE_BUENOS_AIRES")
            .param("ubicacion.ciudad", "CABA")
            .param("ubicacion.barrio", "Belgrano")
            .param("ubicacion.calle", "Cabildo")
            .param("ubicacion.altura", "2000")
            .param("ubicacion.latitud", "-34.6037")
            .param("ubicacion.longitud", "-58.3816"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/home"))
        .andExpect(flash().attribute("mensaje",
            "Tu cuenta se creó correctamente. Ya estás dentro."))
        .andReturn();

    verify(donacionesService).registrarPersonaDonante(any(), eq(sesionNuevo));

    HttpSession resSession = result.getRequest().getSession();
    assertThat(resSession).isNotNull();
    assertThat(resSession.getAttribute(AuthController.ATRIBUTO_SESION)).isEqualTo(sesionNuevo);
    assertThat(resSession.getAttribute(AuthController.ATRIBUTO_REGISTRO)).isNull();
  }
}
