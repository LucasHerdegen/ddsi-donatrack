package com.donatrack.serviciodonaciones.services.implem;

import com.donatrack.serviciodonaciones.dtos.donantes.DonanteDto;
import com.donatrack.serviciodonaciones.dtos.donantes.DonantePostDto;
import com.donatrack.serviciodonaciones.dtos.donantes.DonanteQuery;
import com.donatrack.serviciodonaciones.exceptions.DonanteNullException;
import com.donatrack.serviciodonaciones.mappers.DonanteMapper;
import com.donatrack.serviciodonaciones.repositories.DonanteRepository;
import com.donatrack.serviciodonaciones.services.DonanteService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

import com.donatrack.serviciodonaciones.domain.donantes.Donante;
import com.donatrack.serviciodonaciones.domain.donantes.DonantePendiente;
import com.donatrack.serviciodonaciones.domain.importadorcsv.DonanteInput;
import com.donatrack.serviciodonaciones.domain.importadorcsv.FactoryDonante;
import com.donatrack.serviciodonaciones.domain.importadorcsv.ImportadorCsv;
import com.donatrack.serviciodonaciones.events.CrearUsuarioEvent;
import com.donatrack.serviciodonaciones.events.NotificacionBienvenidaEvent;
import com.donatrack.serviciodonaciones.events.UsuarioRegistradoEvent;
import com.donatrack.serviciodonaciones.repositories.DonantePendienteRepository;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;

@Service
public class DonanteServiceImplem implements DonanteService
{
  private final DonanteRepository donanteRepository;
  private final DonanteMapper donanteMapper;
  private final DonantePendienteRepository donantePendienteRepository;
  private final ApplicationEventPublisher applicationEventPublisher;
  private final String notificacionesApiUrl;

  public DonanteServiceImplem(DonanteRepository donanteRepository, DonanteMapper donanteMapper,
                              DonantePendienteRepository donantePendienteRepository,
                              ApplicationEventPublisher applicationEventPublisher,
                              @Value("${notificaciones.api.url:http://localhost:8084/api/notificaciones}") String notificacionesApiUrl)
  {
    this.donanteRepository = donanteRepository;
    this.donanteMapper = donanteMapper;
    this.donantePendienteRepository = donantePendienteRepository;
    this.applicationEventPublisher = applicationEventPublisher;
    this.notificacionesApiUrl = notificacionesApiUrl;
  }

  @Override
  public List<DonanteDto> getDonantes()
  {
    return this.donanteRepository.findAll().stream()
        .map(this.donanteMapper::donanteToDonanteDto)
        .collect(Collectors.toList());
  }

  @Override
  public Page<DonanteDto> getDonantes(DonanteQuery query)
  {
    if (query == null)
      query = new DonanteQuery();

    int pageNumber = query.getPage() != null && query.getPage() > 0 ? query.getPage() - 1 : 0;
    int pageSize = query.getSize() != null && query.getSize() > 0 ? query.getSize() : 10;
    Pageable pageable = PageRequest.of(pageNumber, pageSize);

    return this.donanteRepository.findConFiltros(query, pageable)
        .map(this.donanteMapper::donanteToDonanteDto);
  }

  @Override
  public DonanteDto getDonante(Long id)
  {
    var donante = this.donanteRepository.findById(id)
        .orElseThrow(() -> new DonanteNullException("El donante no fue encontrado"));

    return this.donanteMapper.donanteToDonanteDto(donante);
  }

  @Override
  public DonanteDto createDonante(Long id, DonantePostDto donantePostDto)
  {
    var donante = this.donanteMapper.donantePostDtoToDonante(id, donantePostDto);
    var savedDonante = this.donanteRepository.save(donante);

    return this.donanteMapper.donanteToDonanteDto(savedDonante);
  }

  @Override
  public DonanteDto updateDonante(Long id, DonantePostDto donantePostDto)
  {
    var donante = this.donanteRepository.findById(id)
        .orElseThrow(() -> new DonanteNullException("El donante no fue encontrado"));

    this.donanteMapper.updateDonanteFromDto(donantePostDto, donante);
    this.donanteRepository.save(donante);

    return this.donanteMapper.donanteToDonanteDto(donante);
  }

  @Override
  public void deleteDonante(Long id)
  {
    this.donanteRepository.deleteById(id);
  }

  @Override
  @Async
  @Transactional
  @SneakyThrows
  public void importarDonantesCsv(byte[] contenidoCsv)
  {
    // El contenido llega ya leido: el MultipartFile original lo borra Tomcat al terminar
    // el request HTTP, que ocurre antes de que este metodo asincrono llegue a ejecutarse.
    Path tempFile = Files.createTempFile("donantes", ".csv");
    try
    {
      Files.write(tempFile, contenidoCsv);
      List<DonanteInput> donantesInput = ImportadorCsv.importarCsv(tempFile.toString());

      for (DonanteInput input : donantesInput)
      {
        String generatedPassword = UUID.randomUUID().toString().substring(0, 8);
        Donante donanteDomain = FactoryDonante.crearDonante(input);

        DonantePendiente pendiente = DonantePendiente.builder()
            .nombre(donanteDomain.getNombre())
            .apellido(donanteDomain.getApellido())
            .documento(donanteDomain.getDocumento())
            .tipoDonante(donanteDomain.getTipoDonante())
            .razonSocial(donanteDomain.getRazonSocial())
            .email(input.getEmail())
            .telefono(input.getTelefono())
            .passwordGenerada(generatedPassword)
            .build();

        this.donantePendienteRepository.save(pendiente);

        this.applicationEventPublisher.publishEvent(new CrearUsuarioEvent(
            input.getEmail(),
            input.getEmail(),
            "DONANTE",
            generatedPassword
        ));
      }
    } finally
    {
      Files.deleteIfExists(tempFile);
    }
  }

  @Override
  @Transactional
  public void finalizarCreacionDonante(UsuarioRegistradoEvent event)
  {
    var pendienteOpt = this.donantePendienteRepository.findByEmail(event.email());
    if (pendienteOpt.isPresent())
    {
      var pendiente = pendienteOpt.get();

      Donante donante = Donante.builder()
          .id(event.id())
          .nombre(pendiente.getNombre())
          .apellido(pendiente.getApellido())
          .documento(pendiente.getDocumento())
          .genero(pendiente.getGenero())
          .razonSocial(pendiente.getRazonSocial())
          .rubro(pendiente.getRubro())
          .tipoDonante(pendiente.getTipoDonante())
          .build();

      this.donanteRepository.save(donante);

      RestClient restClient = RestClient.create();
      if (pendiente.getEmail() != null)
        restClient.post()
            .uri(notificacionesApiUrl + "/usuarios/medios")
            .contentType(MediaType.APPLICATION_JSON)
            .body(
                Map.of("idUsuario", event.id(), "medio", pendiente.getEmail(), "tipo", "EMAIL", "predeterminado", true))
            .retrieve().toBodilessEntity();

      if (pendiente.getTelefono() != null)
        restClient.post()
            .uri(notificacionesApiUrl + "/usuarios/medios")
            .contentType(MediaType.APPLICATION_JSON)
            .body(
                Map.of("idUsuario", event.id(), "medio", pendiente.getTelefono(), "tipo", "WHATSAPP", "predeterminado",
                    false))
            .retrieve().toBodilessEntity();

      this.applicationEventPublisher.publishEvent(new NotificacionBienvenidaEvent(
          event.id(), "Tu contrasena generada es: " + pendiente.getPasswordGenerada()
      ));

      this.donantePendienteRepository.delete(pendiente);
    } else
    {
      DonantePostDto emptyDto = new DonantePostDto(null, null, null, null, null, null, null, null, null);
      this.createDonante(event.id(), emptyDto);
    }
  }
}
