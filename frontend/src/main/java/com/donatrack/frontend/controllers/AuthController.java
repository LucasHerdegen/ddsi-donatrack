package com.donatrack.frontend.controllers;

import com.donatrack.frontend.config.SeguridadUtil;
import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.exceptions.BackendNoDisponibleException;
import com.donatrack.frontend.exceptions.CambioPasswordInvalidoException;
import com.donatrack.frontend.exceptions.CredencialesInvalidasException;
import com.donatrack.frontend.exceptions.DemasiadasSolicitudesException;
import com.donatrack.frontend.exceptions.PerfilNoCompletadoException;
import com.donatrack.frontend.exceptions.UsuarioDuplicadoException;
import com.donatrack.frontend.forms.CambiarPasswordForm;
import com.donatrack.frontend.forms.LoginForm;
import com.donatrack.frontend.forms.Provincia;
import com.donatrack.frontend.forms.RegistroCuentaForm;
import com.donatrack.frontend.forms.RegistroDonanteJuridicoForm;
import com.donatrack.frontend.forms.RegistroEntidadForm;
import com.donatrack.frontend.forms.RegistroPersonaDonanteForm;
import com.donatrack.frontend.forms.TipoCuenta;
import com.donatrack.frontend.forms.TipoOrganizacion;
import com.donatrack.frontend.services.AutenticacionService;
import com.donatrack.frontend.services.DonacionesService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

  public static final String ATRIBUTO_SESION = "sesion";
  public static final String ATRIBUTO_REGISTRO = "registroTipoCuenta";

  private static final String SERVICIO_CAIDO =
      "El servicio de autenticación no está disponible en este momento. "
          + "Probá de nuevo en unos minutos.";

  private final AutenticacionService autenticacionService;
  private final DonacionesService donacionesService;

  public AuthController(AutenticacionService autenticacionService,
                        DonacionesService donacionesService) {
    this.autenticacionService = autenticacionService;
    this.donacionesService = donacionesService;
  }

  @ModelAttribute("provincias")
  public Provincia[] provincias() {
    return Provincia.values();
  }

  @ModelAttribute("tiposDeOrganizacion")
  public TipoOrganizacion[] tiposDeOrganizacion() {
    return TipoOrganizacion.values();
  }

  @GetMapping("/login")
  public String mostrarLogin(Model model) {
    model.addAttribute("titulo", "Iniciar sesión");
    model.addAttribute("loginForm", new LoginForm());

    return "auth/login";
  }

  @PostMapping("/login")
  public String iniciarSesion(@Valid @ModelAttribute("loginForm") LoginForm loginForm,
                              BindingResult bindingResult,
                              HttpSession session,
                              Model model) {
    model.addAttribute("titulo", "Iniciar sesión");

    if (bindingResult.hasErrors()) {
      return "auth/login";
    }

    try {
      SesionUsuario sesion =
          this.autenticacionService.login(loginForm.getIdentificador(), loginForm.getPassword());
      session.setAttribute(ATRIBUTO_SESION, sesion);

      if (SeguridadUtil.esChofer(session)) {
        return "redirect:/chofer/rutas";
      }
      return "redirect:/home";
    } catch (DemasiadasSolicitudesException e) {
      model.addAttribute("error", e.getMessage());

      return "auth/login";
    } catch (CredencialesInvalidasException e) {
      model.addAttribute("error", "Usuario o contraseña incorrectos");

      return "auth/login";
    } catch (BackendNoDisponibleException e) {
      model.addAttribute("error", SERVICIO_CAIDO);

      return "auth/login";
    }
  }

  @GetMapping("/registro")
  public String mostrarRegistroCuenta(HttpSession session, Model model) {
    if (session.getAttribute(ATRIBUTO_REGISTRO) != null) {
      return "redirect:/registro/perfil";
    }

    model.addAttribute("titulo", "Crear cuenta");
    model.addAttribute("registroCuentaForm", new RegistroCuentaForm());
    model.addAttribute("tiposDeCuenta", TipoCuenta.disponiblesPara(SeguridadUtil.esAdmin(session)));

    return "auth/registro-cuenta";
  }

  @PostMapping("/registro")
  public String crearCuenta(@Valid @ModelAttribute("registroCuentaForm") RegistroCuentaForm form,
                            BindingResult bindingResult,
                            HttpSession session,
                            Model model,
                            RedirectAttributes redirectAttributes) {
    boolean esAdmin = SeguridadUtil.esAdmin(session);
    model.addAttribute("titulo", "Crear cuenta");
    model.addAttribute("tiposDeCuenta", TipoCuenta.disponiblesPara(esAdmin));

    if (!form.passwordsCoinciden()) {
      bindingResult.rejectValue("confirmacionPassword", "error.confirmacionPassword",
          "Las contraseñas no coinciden");
    }

    if (bindingResult.hasErrors()) {
      return "auth/registro-cuenta";
    }

    if (form.getTipoCuenta().isSoloAdmin() && !esAdmin) {
      return "redirect:/forbidden";
    }

    SesionUsuario sesion;

    try {
      sesion = this.autenticacionService.registrar(
          form.getUsername(), form.getEmail(), form.getPassword(), form.getTipoCuenta().getRol());
    } catch (DemasiadasSolicitudesException | CredencialesInvalidasException e) {
      model.addAttribute("error", e.getMessage());

      return "auth/registro-cuenta";
    } catch (UsuarioDuplicadoException e) {
      bindingResult.rejectValue("username", "error.username", e.getMessage());

      return "auth/registro-cuenta";
    } catch (BackendNoDisponibleException e) {
      model.addAttribute("error", SERVICIO_CAIDO);

      return "auth/registro-cuenta";
    }

    if (form.getTipoCuenta() == TipoCuenta.CHOFER) {
      redirectAttributes.addFlashAttribute(
          "mensajeExito",
          "Cuenta de chofer '" + form.getUsername() + "' creada correctamente.");
      return "redirect:/registro";
    }

    session.setAttribute(ATRIBUTO_SESION, sesion);
    session.setAttribute(ATRIBUTO_REGISTRO, form.getTipoCuenta());

    return "redirect:/registro/perfil";
  }

  @GetMapping("/registro/perfil")
  public String mostrarRegistroPerfil(HttpSession session, Model model) {
    TipoCuenta tipoCuenta = (TipoCuenta) session.getAttribute(ATRIBUTO_REGISTRO);

    if (tipoCuenta == null) {
      return "redirect:/registro";
    }

    model.addAttribute("titulo", "Completar perfil");

    return switch (tipoCuenta) {
      case PERSONA_DONANTE -> {
        model.addAttribute("personaDonanteForm", new RegistroPersonaDonanteForm());
        yield "auth/registro-persona-donante";
      }
      case DONANTE_JURIDICO -> {
        model.addAttribute("donanteJuridicoForm", new RegistroDonanteJuridicoForm());
        yield "auth/registro-donante-juridico";
      }
      case ENTIDAD_BENEFICIARIA -> {
        model.addAttribute("entidadForm", new RegistroEntidadForm());
        yield "auth/registro-entidad";
      }
      case CHOFER -> {
        session.removeAttribute(ATRIBUTO_REGISTRO);
        yield "redirect:/chofer/rutas";
      }
    };
  }

  @PostMapping("/registro/perfil/persona")
  public String registrarPersonaDonante(
      @Valid @ModelAttribute("personaDonanteForm") RegistroPersonaDonanteForm form,
      BindingResult bindingResult,
      HttpSession session,
      Model model,
      RedirectAttributes redirectAttributes) {
    if (registroInterrumpido(session)) {
      return "redirect:/registro";
    }

    model.addAttribute("titulo", "Completar perfil");

    if (bindingResult.hasErrors()) {
      return "auth/registro-persona-donante";
    }

    try {
      this.donacionesService.registrarPersonaDonante(form, sesionDe(session));
    } catch (PerfilNoCompletadoException e) {
      model.addAttribute("error", e.getMessage());

      return "auth/registro-persona-donante";
    }

    return finalizarRegistro(session, redirectAttributes);
  }

  @PostMapping("/registro/perfil/juridico")
  public String registrarDonanteJuridico(
      @Valid @ModelAttribute("donanteJuridicoForm") RegistroDonanteJuridicoForm form,
      BindingResult bindingResult,
      HttpSession session,
      Model model,
      RedirectAttributes redirectAttributes) {
    if (registroInterrumpido(session)) {
      return "redirect:/registro";
    }

    model.addAttribute("titulo", "Completar perfil");

    if (bindingResult.hasErrors()) {
      return "auth/registro-donante-juridico";
    }

    try {
      this.donacionesService.registrarDonanteJuridico(form, sesionDe(session));
    } catch (PerfilNoCompletadoException e) {
      model.addAttribute("error", e.getMessage());

      return "auth/registro-donante-juridico";
    }

    return finalizarRegistro(session, redirectAttributes);
  }

  @PostMapping("/registro/perfil/entidad")
  public String registrarEntidad(
      @Valid @ModelAttribute("entidadForm") RegistroEntidadForm form,
      BindingResult bindingResult,
      HttpSession session,
      Model model,
      RedirectAttributes redirectAttributes) {
    if (registroInterrumpido(session)) {
      return "redirect:/registro";
    }

    model.addAttribute("titulo", "Completar perfil");

    if (bindingResult.hasErrors()) {
      return "auth/registro-entidad";
    }

    try {
      this.donacionesService.registrarEntidadBeneficiaria(form, sesionDe(session));
    } catch (PerfilNoCompletadoException e) {
      model.addAttribute("error", e.getMessage());

      return "auth/registro-entidad";
    }

    return finalizarRegistro(session, redirectAttributes);
  }

  @GetMapping("/cambiar-password")
  public String mostrarCambiarPassword(HttpSession session, Model model) {
    if (sesionDe(session) == null) {
      return "redirect:/login";
    }

    model.addAttribute("titulo", "Cambiar contraseña");
    model.addAttribute("cambiarPasswordForm", new CambiarPasswordForm());
    model.addAttribute("contenido", "auth/cambiar-password");

    return "layout/base";
  }

  @PostMapping("/cambiar-password")
  public String cambiarPassword(
      @Valid @ModelAttribute("cambiarPasswordForm") CambiarPasswordForm form,
      BindingResult bindingResult,
      HttpSession session,
      Model model,
      RedirectAttributes redirectAttributes) {
    if (sesionDe(session) == null) {
      return "redirect:/login";
    }

    model.addAttribute("titulo", "Cambiar contraseña");
    model.addAttribute("contenido", "auth/cambiar-password");

    if (!form.passwordsCoinciden()) {
      bindingResult.rejectValue("confirmacionPassword", "error.confirmacionPassword",
          "Las contraseñas no coinciden");
    }

    if (!bindingResult.hasFieldErrors("passwordActual")
        && !bindingResult.hasFieldErrors("nuevaPassword")
        && !form.nuevaEsDistintaALaActual()) {
      bindingResult.rejectValue("nuevaPassword", "error.nuevaPassword",
          "La nueva contraseña debe ser distinta a la actual");
    }

    if (bindingResult.hasErrors()) {
      return "layout/base";
    }

    try {
      SesionUsuario sesionRenovada = this.autenticacionService.cambiarPassword(
          form.getPasswordActual(), form.getNuevaPassword());
      session.setAttribute(ATRIBUTO_SESION, sesionRenovada);
      redirectAttributes.addFlashAttribute(
          "mensajeExito", "Tu contraseña se actualizó correctamente.");

      return "redirect:/cambiar-password";
    } catch (DemasiadasSolicitudesException | CambioPasswordInvalidoException e) {
      model.addAttribute("error", e.getMessage());

      return "layout/base";
    } catch (CredencialesInvalidasException e) {
      session.invalidate();
      redirectAttributes.addFlashAttribute("error", e.getMessage());

      return "redirect:/login";
    } catch (BackendNoDisponibleException e) {
      model.addAttribute("error", SERVICIO_CAIDO);

      return "layout/base";
    }
  }

  @PostMapping("/logout")
  public String cerrarSesion(HttpSession session) {
    session.invalidate();

    return "redirect:/home";
  }

  private boolean registroInterrumpido(HttpSession session) {
    return session.getAttribute(ATRIBUTO_REGISTRO) == null
        || session.getAttribute(ATRIBUTO_SESION) == null;
  }

  private SesionUsuario sesionDe(HttpSession session) {
    return (SesionUsuario) session.getAttribute(ATRIBUTO_SESION);
  }

  private String finalizarRegistro(HttpSession session, RedirectAttributes redirectAttributes) {
    session.removeAttribute(ATRIBUTO_REGISTRO);
    redirectAttributes.addFlashAttribute("mensaje",
        "Tu cuenta se creó correctamente. Ya estás dentro.");

    return "redirect:/home";
  }
}
