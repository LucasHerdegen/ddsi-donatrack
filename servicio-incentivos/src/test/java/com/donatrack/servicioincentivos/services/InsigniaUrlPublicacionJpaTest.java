package com.donatrack.servicioincentivos.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.donatrack.servicioincentivos.domain.donante.CategoriaDonante;
import com.donatrack.servicioincentivos.domain.donante.Donante;
import com.donatrack.servicioincentivos.domain.mision.HabilDonador;
import com.donatrack.servicioincentivos.domain.mision.Insignia;
import com.donatrack.servicioincentivos.domain.mision.Mision;
import com.donatrack.servicioincentivos.domain.mision.Racha;
import com.donatrack.servicioincentivos.dto.DonacionEntregadaRequest;
import com.donatrack.servicioincentivos.dto.DonacionEventoRequest;
import com.donatrack.servicioincentivos.dto.InsigniaObtenidaEvento;
import com.donatrack.servicioincentivos.repositories.DonanteJpaRepository;
import com.donatrack.servicioincentivos.repositories.InsigniaJpaRepository;
import com.donatrack.servicioincentivos.repositories.MisionJpaRepository;
import com.donatrack.servicioincentivos.repositories.categoriaDonateJpaRepository;
import com.donatrack.servicioincentivos.repositories.implem.DonanteRepositoryImplem;
import com.donatrack.servicioincentivos.services.implem.DonacionServiceImplem;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
@Import({DonacionServiceImplem.class, DonanteRepositoryImplem.class})
@TestPropertySource(properties = {
    "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "donatrack.events.exchange=eventos",
    "donatrack.events.routing-keys.incentivos-mision-cumplida=mision.cumplida",
    "donatrack.events.routing-keys.incentivos-insignia=insignia.cumplida",
    "donatrack.events.routing-keys.incentivos-categoria=cambio.categoria"
})
class InsigniaUrlPublicacionJpaTest {

  @Autowired
  private DonacionService donacionService;

  @Autowired
  private DonanteJpaRepository donanteJpaRepository;

  @Autowired
  private MisionJpaRepository misionJpaRepository;

  @Autowired
  private InsigniaJpaRepository insigniaJpaRepository;

  @Autowired
  private categoriaDonateJpaRepository categoriaRepository;

  @Autowired
  private EntityManager entityManager;

  @MockitoBean
  private AmqpTemplate rabbitTemplate;

  @MockitoBean
  private NotificacionInsigniaN8nService notificacionInsigniaN8nService;

  @AfterEach
  void limpiarBase() {
    donanteJpaRepository.deleteAll();
    misionJpaRepository.deleteAll();
    insigniaJpaRepository.deleteAll();
    categoriaRepository.deleteAll();
  }

  @Test
  void persistirUrlPublicacionEnBaseDeDatosTrasCommitDeMisionCumplida() {
    CategoriaDonante colaborador = categoriaRepository.save(new CategoriaDonante("Colaborador", 1));
    CategoriaDonante sostenedor = categoriaRepository.save(new CategoriaDonante("Sostenedor", 2));

    Insignia moldeHabil = insigniaJpaRepository.save(
        new Insignia(null, "Hábil Donador", "50 o más bienes", "habil.svg", null));
    Insignia moldeFrecuente = insigniaJpaRepository.save(
        new Insignia(null, "Donante Frecuente", "3 meses consecutivos", "frecuente.svg", null));

    Mision racha = misionJpaRepository.save(new Mision(
        null, "Racha Constante", "3 meses", moldeFrecuente, 3, new Racha(), null, sostenedor));
    Mision granAporte = misionJpaRepository.save(new Mision(
        null, "Gran Aporte", "Dona 50 o más artículos", moldeHabil, 50,
        new HabilDonador(), racha.getId(), colaborador));

    Donante valentina = new Donante(7L, "Valentina García", colaborador, granAporte);
    valentina.agregarInsignia(new Insignia(
        null, "Primera Donación", "Primera donación", "star.svg", LocalDate.of(2026, 10, 15)));
    donanteJpaRepository.saveAndFlush(valentina);

    String urlEsperada = "https://mastodon.social/@DonanteAnonimo/999000111";
    when(notificacionInsigniaN8nService.publicarInsignia(any(InsigniaObtenidaEvento.class)))
        .thenReturn(Optional.of(urlEsperada));

    donacionService.procesarEventoDonacion(
        new DonacionEventoRequest(901L, 7L, "Alimentos", 60, LocalDate.now()));
    donacionService.procesarDonacionEntregada(
        901L, new DonacionEntregadaRequest(901L, 7L, 17L, "Alimentos", 60, LocalDate.now()));

    List<Insignia> insigniasOtorgadas = insigniaJpaRepository.findAll().stream()
        .filter(i -> i.getFecha() != null && "Hábil Donador".equals(i.getNombre()))
        .toList();

    assertThat(insigniasOtorgadas).hasSize(1);
    assertThat(insigniasOtorgadas.getFirst().getUrlPublicacion()).isEqualTo(urlEsperada);

    Number cantidadEnTablaPropia = (Number) entityManager
        .createNativeQuery("SELECT COUNT(*) FROM donante_incentivo WHERE id = 7")
        .getSingleResult();
    assertThat(cantidadEnTablaPropia.longValue()).isEqualTo(1L);
  }
}
