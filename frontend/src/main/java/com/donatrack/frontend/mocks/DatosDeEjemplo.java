package com.donatrack.frontend.mocks;

import com.donatrack.frontend.dto.vistas.UbicacionCamionDto;
import com.donatrack.frontend.dto.vistas.CamionDto;
import com.donatrack.frontend.dto.vistas.CategoriaDto;
import com.donatrack.frontend.dto.vistas.DonacionDestacadaDto;
import com.donatrack.frontend.dto.vistas.DonanteRankingDto;
import com.donatrack.frontend.dto.vistas.DonacionFiltroDto;
import com.donatrack.frontend.dto.vistas.EstadoDto;
import com.donatrack.frontend.dto.vistas.SubcategoriaDto;
import com.donatrack.frontend.dto.vistas.DonanteDto;
import com.donatrack.frontend.dto.vistas.TipoDonante;
import com.donatrack.frontend.dto.api.donaciones.UbicacionDto;
import com.donatrack.frontend.dto.api.donaciones.DonacionSegmentadaDto;
import com.donatrack.frontend.dto.api.donaciones.BienDto;
import com.donatrack.frontend.dto.vistas.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import com.donatrack.frontend.dto.vistas.MetricasDonanteDto;
import com.donatrack.frontend.dto.vistas.RankingAlgoritmoDto;
import com.donatrack.frontend.dto.vistas.NecesidadMaterialDto;

public final class DatosDeEjemplo {

  private static final String FOTO_ALIMENTOS =
      "https://images.unsplash.com/photo-1551462147-ff29053bfc14?q=80&w=1470&auto=format&fit=crop";
  private static final String FOTO_MOBILIARIO =
      "https://images.unsplash.com/photo-1524758631624-e2822e304c36?q=80&w=1470&auto=format&fit=crop";
  private static final String FOTO_ABRIGO =
      "https://images.unsplash.com/photo-1544022613-e87ca75a784a?q=80&w=1470&auto=format&fit=crop";


  private DatosDeEjemplo() {
  }

  public static List<DonacionDestacadaDto> entregadas() {
    LocalDate hoy = LocalDate.now();

    return List.of(
        new DonacionDestacadaDto(
            "100 paquetes de fideos",
            "Comedor Escobar Sonrisas",
            FOTO_ALIMENTOS,
            hoy.minusDays(3),
            -34.35115, -58.78980),
        new DonacionDestacadaDto(
            "Lote de mobiliario (mesas y sillas)",
            "Escuela Rural N° 12",
            FOTO_MOBILIARIO,
            hoy.minusDays(8),
            -34.57030, -59.10500),
        new DonacionDestacadaDto(
            "50 camperas de abrigo",
            "Hospital Gandulfo",
            FOTO_ABRIGO,
            hoy.minusDays(15),
            -34.76030, -58.40640),
        new DonacionDestacadaDto(
            "50 tetra-packs de puré de tomate",
            "La isla de Jeff",
            null,
            hoy.minusDays(21),
            -34.58750, -58.42000),
        new DonacionDestacadaDto(
            "30 cajas de leche en polvo",
            "Comedor Escobar Sonrisas",
            FOTO_ALIMENTOS,
            hoy.minusDays(26),
            -34.35115, -58.78980),
        new DonacionDestacadaDto(
            "Material didáctico",
            "Hogar de Niños San Martín",
            null,
            hoy.minusDays(45),
            -34.57070, -58.53700)
    );
  }

  public static List<EstadoDto> estados() {
    return List.of(
        new EstadoDto(1L, "En camino"),
        new EstadoDto(2L, "Entregada"),
        new EstadoDto(3L, "En depósito"),
        new EstadoDto(4L, "Asignada")
    );
  }

  public static List<CategoriaDto> categorias() {
    return List.of(
        new CategoriaDto(1L, "Alimentos"),
        new CategoriaDto(2L, "Indumentaria"),
        new CategoriaDto(3L, "Mobiliario")
    );
  }

  public static List<SubcategoriaDto> subcategorias() {
    return List.of(
        new SubcategoriaDto(10L, "No perecederos", 1L),
        new SubcategoriaDto(11L, "Frescos", 1L),
        new SubcategoriaDto(20L, "Ropa de invierno", 2L),
        new SubcategoriaDto(21L, "Calzado", 2L),
        new SubcategoriaDto(30L, "Escolar", 3L)
    );
  }

  public static List<DonacionFiltroDto> donacionesEnCurso() {
    EstadoDto enCamino = new EstadoDto(1L, "En camino");
    EstadoDto asignada = new EstadoDto(4L, "Asignada");

    UbicacionCamionDto camion1 = new UbicacionCamionDto("AB 123 CD", -34.6037, -58.3816);
    UbicacionCamionDto camion2 = new UbicacionCamionDto("EF 456 GH", -34.7037, -58.2816);

    return List.of(
        new DonacionFiltroDto(12345L, enCamino, camion1),
        new DonacionFiltroDto(12346L, asignada, null),
        new DonacionFiltroDto(12347L, enCamino, camion2)
    );
  }

  public static List<com.donatrack.frontend.dto.vistas.EntidadBeneficiariaVistaDto> entidadesBeneficiarias() {
    return List.of(
        new com.donatrack.frontend.dto.vistas.EntidadBeneficiariaVistaDto(
            1L,
            "Comedor Escobar Sonrisas",
            "Brindamos alimentos y apoyo escolar a más de 150 niños de la zona de Escobar.",
            "Asistencia Alimentaria",
            FOTO_ALIMENTOS),
        new com.donatrack.frontend.dto.vistas.EntidadBeneficiariaVistaDto(
            2L,
            "Escuela Rural N° 12",
            "Escuela pública en zona rural que necesita constante mantenimiento y materiales.",
            "Educación",
            FOTO_MOBILIARIO),
        new com.donatrack.frontend.dto.vistas.EntidadBeneficiariaVistaDto(
            3L,
            "Hospital Gandulfo",
            "Hospital público de Lomas de Zamora. Recibimos ropa y abrigo para pacientes.",
            "Salud",
            FOTO_ABRIGO)
    );
  }

  public static List<com.donatrack.frontend.dto.vistas.MisionDto> misiones() {
    return List.of(
        new com.donatrack.frontend.dto.vistas.MisionDto("Súper Donante", "Realiza 5 donaciones en un mes.", 3, 5, false),
        new com.donatrack.frontend.dto.vistas.MisionDto("Amigo del Invierno", "Dona 20 prendas de abrigo.", 20, 20, true),
        new com.donatrack.frontend.dto.vistas.MisionDto("Nutrición Constante", "Dona alimentos 3 veces este año.", 1, 3, false)
    );
  }

  public static List<com.donatrack.frontend.dto.vistas.InsigniaDto> insignias() {
    return List.of(
        new com.donatrack.frontend.dto.vistas.InsigniaDto("Primera Donación", "https://api.dicebear.com/7.x/icons/svg?icon=star&backgroundColor=f59e0b", true),
        new com.donatrack.frontend.dto.vistas.InsigniaDto("Donante Frecuente", "https://api.dicebear.com/7.x/icons/svg?icon=heart&backgroundColor=ef4444", true),
        new com.donatrack.frontend.dto.vistas.InsigniaDto("Héroe del Invierno", "https://api.dicebear.com/7.x/icons/svg?icon=snowflake&backgroundColor=3b82f6", false),
        new com.donatrack.frontend.dto.vistas.InsigniaDto("Solidaridad Extrema", "https://api.dicebear.com/7.x/icons/svg?icon=shield&backgroundColor=8b5cf6", false)
    );
  }

  public static List<com.donatrack.frontend.dto.vistas.CategoriaDonanteDto> categoriasDonante() {
    return List.of(
        new com.donatrack.frontend.dto.vistas.CategoriaDonanteDto("Colaborador", "Nivel inicial para quienes recién comienzan a ayudar."),
        new com.donatrack.frontend.dto.vistas.CategoriaDonanteDto("Sostenedor", "Para aquellos que realizan donaciones de forma constante."),
        new com.donatrack.frontend.dto.vistas.CategoriaDonanteDto("Transformador", "El nivel más alto para donantes de gran impacto.")
    );
  }

  public static List<com.donatrack.frontend.dto.vistas.NotificacionDto> notificaciones() {
    return List.of(
        new com.donatrack.frontend.dto.vistas.NotificacionDto(1L, "¡Misión Cumplida!", "Has completado la misión 'Amigo del Invierno'. ¡Felicidades!", "Hace 2 horas", false, "MISION"),
        new com.donatrack.frontend.dto.vistas.NotificacionDto(2L, "Camión asignado", "Un camión ha sido asignado a tu donación #12345.", "Hace 5 horas", false, "DONACION"),
        new com.donatrack.frontend.dto.vistas.NotificacionDto(3L, "Donación entregada", "Tu donación de 50 camperas de abrigo ha llegado a destino.", "Ayer", true, "DONACION"),
        new com.donatrack.frontend.dto.vistas.NotificacionDto(4L, "Nueva campaña", "El Hospital Gandulfo necesita más abrigos, ¿te sumas?", "Hace 3 días", true, "INFO")
    );
  }

  public static List<CamionDto> camiones() {
    return List.of(
        new CamionDto("1", 20.5, 3.2, 5000.0, "AB 123 CD"),
        new CamionDto("2", 15.0, 2.8, 3500.0, "EF 456 GH"),
        new CamionDto("3", 30.0, 4.0, 8000.0, "IJ 789 KL"),
        new CamionDto("4", 10.0, 2.5, 2000.0, "MN 012 OP")
    );
  }

  public static List<DonanteDto> donantes() {
    return List.of(
        new DonanteDto(1L, "Laura", "Gómez", null, 30123456L, "Femenino", null, null, null, TipoDonante.PERSONA),
        new DonanteDto(2L, "Martín", "Rodríguez", null, 25987654L, "Masculino", null, null, null, TipoDonante.PERSONA),
        new DonanteDto(3L, null, null, null, null, null, null, "Fundación Solidaria", "Asistencia", TipoDonante.ONG),
        new DonanteDto(4L, "Sofía", "López", null, 40111222L, "Femenino", null, null, null, TipoDonante.PERSONA),
        new DonanteDto(5L, null, null, null, null, null, null, "TechCorp S.A.", "Tecnología", TipoDonante.EMPRESA),
        new DonanteDto(6L, "Lucas", "Fernández", null, 32333444L, "Masculino", null, null, null, TipoDonante.PERSONA),
        new DonanteDto(7L, "Valentina", "García", null, 28777888L, "Femenino", null, null, null, TipoDonante.PERSONA),
        new DonanteDto(8L, null, null, null, null, null, null, "Ministerio de Desarrollo", "Gobierno", TipoDonante.GUBERNAMENTAL),
        new DonanteDto(9L, "Diego", "Ramírez", null, 35666777L, "Masculino", null, null, null, TipoDonante.PERSONA),
        new DonanteDto(10L, null, null, null, null, null, null, "Comedor Los Pibes", "Alimentación", TipoDonante.ONG),
        new DonanteDto(11L, "Camila", "Torres", null, 41222333L, "Femenino", null, null, null, TipoDonante.PERSONA),
        new DonanteDto(12L, "Facundo", "Díaz", null, 29444555L, "Masculino", null, null, null, TipoDonante.PERSONA),
        new DonanteDto(13L, null, null, null, null, null, null, "Supermercados El Ahorro", "Retail", TipoDonante.EMPRESA),
        new DonanteDto(14L, "Florencia", "Ruiz", null, 38555666L, "Femenino", null, null, null, TipoDonante.PERSONA)
    );
  }

  public static List<DonanteRankingDto> ranking() {
    return List.of(
        new DonanteRankingDto(1L, 1L, "Laura Gómez", 15L),
        new DonanteRankingDto(2L, 4L, "Sofía López", 12L),
        new DonanteRankingDto(3L, 2L, "Martín Rodríguez", 10L),
        new DonanteRankingDto(4L, 6L, "Lucas Fernández", 8L),
        new DonanteRankingDto(5L, 7L, "Valentina García", 7L),
        new DonanteRankingDto(6L, 9L, "Diego Ramírez", 5L),
        new DonanteRankingDto(7L, 11L, "Camila Torres", 4L),
        new DonanteRankingDto(8L, 12L, "Facundo Díaz", 3L),
        new DonanteRankingDto(9L, 14L, "Florencia Ruiz", 2L),
        new DonanteRankingDto(10L, 3L, "Fundación Solidaria", 1L)
    );
  }
  public static MetricasDonanteDto metricasDonante(Long donanteId) {
    return new MetricasDonanteDto(
        42L,
        15L,
        7,
        Map.ofEntries(
            Map.entry("2023-11", 3L),
            Map.entry("2023-12", 5L),
            Map.entry("2024-01", 2L),
            Map.entry("2024-02", 7L),
            Map.entry("2024-03", 4L),
            Map.entry("2024-04", 6L),
            Map.entry("2024-05", 8L),
            Map.entry("2024-06", 5L),
            Map.entry("2024-07", 3L),
            Map.entry("2024-08", 9L),
            Map.entry("2024-09", 12L),
            Map.entry("2024-10", 15L)
        )
    );
  }
  public static List<com.donatrack.frontend.dto.vistas.NecesidadDto>obtenerNecesidades(Long id){

   return List.of(
           new NecesidadDto(
                   21L,
                   "Alimentos no perecederos",
                   "Se necesitan arroz, fideos, legumbres y conservas para abastecer el comedor.",
                   35,
                   true,
                   LocalDate.of(2026, 9, 15),
                   new SubcategoriDto(1L, "Alimentos"),
                   true
           ),

           new NecesidadDto(
                   34L,
                   "Ropa de abrigo",
                   "Abrigos, camperas y frazadas para personas durante la temporada de invierno.",
                   12,
                   false,
                   LocalDate.of(2026, 9, 20),
                   new SubcategoriDto(2L, "Indumentaria"),
                   false
           ),

           new NecesidadDto(
                   25L,
                   "Productos de higiene",
                   "Jabón, shampoo, pasta dental, cepillos de dientes y otros productos de higiene personal.",
                   48,
                   true,
                   LocalDate.of(2026, 9, 22),
                   new SubcategoriDto(3L, "Higiene"),
                   true
           ),

           new NecesidadDto(
                   22L,
                   "Útiles escolares",
                   "Cuadernos, lápices, lapiceras, mochilas y materiales para los estudiantes.",
                   27,
                   false,
                   LocalDate.of(2026, 9, 28),
                   new SubcategoriDto(4L, "Educación"),
                   false
           ),

           new NecesidadDto(
                   36L,
                   "Medicamentos básicos",
                   "Medicamentos de uso frecuente y elementos básicos para el botiquín de la institución.",
                   8,
                   true,
                   LocalDate.of(2026, 10, 1),
                   new SubcategoriDto(5L, "Salud"),
                   true
           ));
  }

  public static void eliminarNecesidad(Long id,Long idEntidad)
  {
    //todo
  }

    public static void crearNecesidad(NecesidadDto necesidad) {
    //todo
    }

    public static List<DonacionesAsignadasDto> obtenerDonacionesAsignadas(Long id) {
       return List.of(
                    new DonacionesAsignadasDto(
                            1L,
                            "125",
                            "RECIBIDA",
                            LocalDate.of(2026, 10, 1),
                            3
                    ),

                    new DonacionesAsignadasDto(
                            2L,
                            "126",
                            "EN_TRASLADO",
                            LocalDate.of(2026, 10, 2),
                            5
                    ),

                    new DonacionesAsignadasDto(
                            3L,
                            "127",
                            "ASIGNADA",
                            LocalDate.of(2026, 10, 3),
                            2
                    ),

                    new DonacionesAsignadasDto(
                            4L,
                            "128",
                            "ENTREGADA",
                            LocalDate.of(2026, 10, 4),
                            4
                    ),

                    new DonacionesAsignadasDto(
                            5L,
                            "129",
                            "ENTREGA_FALLIDA",
                            LocalDate.of(2026, 10, 5),
                            1
                    )
    );
    }

    public static List<NotificacionDto> obtenerNotificaciones() {
      return List.of(
              new NotificacionDto(
                      1L,
                      "Donación recibida",
                      "La donación #125 fue recibida correctamente por la entidad beneficiaria.",
                      "Hace 10 minutos",
                      false,
                      "DONACION"
              ),
              new NotificacionDto(
                      2L,
                      "Nueva misión disponible",
                      "Tenés una nueva misión de entrega asignada. Revisá los detalles para comenzar.",
                      "Hace 1 hora",
                      false,
                      "MISION"
              ),
              new NotificacionDto(
                      3L,
                      "Donación entregada",
                      "La donación #118 fue entregada exitosamente.",
                      "Ayer",
                      true,
                      "DONACION"
              ),
              new NotificacionDto(
                      4L,
                      "Recordatorio",
                      "Recordá mantener actualizadas las necesidades de tu entidad.",
                      "Hace 2 días",
                      true,
                      "INFO"
              ),
              new NotificacionDto(
                      5L,
                      "Nueva donación asignada",
                      "Se asignó una nueva donación a una necesidad de tu entidad.",
                      "Hace 3 días",
                      false,
                      "DONACION"
              )
      );
    }

    public static List<CoordenadasDto> obtenerCoordenadas() {
        return  List.of(
                new CoordenadasDto(
                        1L,
                        -34.6037,
                        -58.3816,
                        "AA123BB",
                        LocalDate.of(2026, 10, 7)
                ),
                new CoordenadasDto(
                        2L,
                        -34.6158,
                        -58.4333,
                        "AB456CD",
                        LocalDate.of(2026, 10, 6)
                ),
                new CoordenadasDto(
                        3L,
                        -34.5895,
                        -58.3974,
                        "AC789EF",
                        LocalDate.of(2026, 10, 5)
                ),
                new CoordenadasDto(
                        4L,
                        -34.6506,
                        -58.6167,
                        "AD321FG",
                        LocalDate.of(2026, 10, 4)
                ),
                new CoordenadasDto(
                        5L,
                        -34.5708,
                        -58.4233,
                        "AE654HI",
                        LocalDate.of(2026, 10, 3)
                )

        );
    }

  public static List<DonacionSegmentadaDto> donacionesSegmentadasPendientes() {
    return List.of(
        new DonacionSegmentadaDto(1L, "Lote de alimentos perecederos", "PENDIENTE", null, null, null, null, 50, LocalDate.now().minusDays(2), new SubcategoriaDto(11L, "Frescos", 1L)),
        new DonacionSegmentadaDto(2L, "Lote de indumentaria de invierno", "PENDIENTE", null, null, null, null, 100, LocalDate.now().minusDays(5), new SubcategoriaDto(20L, "Ropa de invierno", 2L)),
        new DonacionSegmentadaDto(3L, "Kits escolares completos", "PENDIENTE", null, null, null, null, 200, LocalDate.now().minusDays(1), new SubcategoriaDto(30L, "Escolar", 3L)),
        new DonacionSegmentadaDto(4L, "Cajas de leche en polvo", "PENDIENTE", null, null, null, null, 30, LocalDate.now().minusDays(10), new SubcategoriaDto(10L, "No perecederos", 1L)),
        new DonacionSegmentadaDto(5L, "Pares de calzado deportivo", "PENDIENTE", null, null, null, null, 45, LocalDate.now().minusDays(4), new SubcategoriaDto(21L, "Calzado", 2L)),
        new DonacionSegmentadaDto(6L, "Mobiliario para aulas", "PENDIENTE", null, null, null, null, 15, LocalDate.now().minusDays(8), new SubcategoriaDto(31L, "Pupitres", 3L)),
        new DonacionSegmentadaDto(7L, "Paquetes de fideos", "PENDIENTE", null, null, null, null, 120, LocalDate.now().minusDays(3), new SubcategoriaDto(10L, "No perecederos", 1L))
    );
  }

  private static final List<DonacionSegmentadaDto> donacionesEnDeposito = new java.util.ArrayList<>(List.of(
        new DonacionSegmentadaDto(8L, "Lote de alimentos frescos", "EN_DEPOSITO", null, List.of(
            new BienDto("Fideos", null, LocalDate.now().plusDays(10)),
            new BienDto("Salsa", null, LocalDate.now().plusDays(5))
        ), null, null, 10, LocalDate.now().minusDays(2), new SubcategoriaDto(11L, "Frescos", 1L)),
        new DonacionSegmentadaDto(9L, "Cajas de alfajores", "EN_DEPOSITO", null, List.of(
            new BienDto("Alfajores", null, LocalDate.now().plusDays(30))
        ), null, null, 5, LocalDate.now().minusDays(1), new SubcategoriaDto(10L, "No perecederos", 1L))
  ));

  public static List<DonacionSegmentadaDto> donacionesSegmentadasEnDeposito() {
    return new java.util.ArrayList<>(donacionesEnDeposito);
  }

  public static void removerDonacionEnDeposito(Long id) {
    donacionesEnDeposito.removeIf(donacion -> donacion.id().equals(id));
  }

  public static List<RankingAlgoritmoDto> rankingAlgoritmos(Long donacionSegmentadaId) {
    List<NecesidadMaterialDto> necesidades1 = List.of(
            new NecesidadMaterialDto(1L, 101L, "Alimentos no perecederos para comedor", 50, true),
            new NecesidadMaterialDto(2L, 102L, "Ropa de abrigo de invierno", 20, false),
            new NecesidadMaterialDto(3L, 103L, "Kits de higiene personal", 15, true)
    );

    List<NecesidadMaterialDto> necesidades2 = List.of(
            new NecesidadMaterialDto(4L, 104L, "Pupitres y sillas para escuela", 30, false),
            new NecesidadMaterialDto(5L, 105L, "Útiles escolares (cuadernos, lápices)", 100, false)
    );

    return List.of(
            new RankingAlgoritmoDto("Algoritmo de Proximidad Geográfica", necesidades1),
            new RankingAlgoritmoDto("Algoritmo de Prioridad por Urgencia", necesidades2)
    );
  }
}
