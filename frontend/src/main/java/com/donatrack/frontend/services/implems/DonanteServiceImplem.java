package com.donatrack.frontend.services.implems;

import com.donatrack.frontend.dto.vistas.DonanteDto;
import com.donatrack.frontend.services.DonanteService;
import org.springframework.stereotype.Service;

import java.util.List;
import com.donatrack.frontend.dto.vistas.TipoDonante;

@Service
public class DonanteServiceImplem implements DonanteService {

    private List<DonanteDto> mockData;
    private static final int PAGE_SIZE = 6;

    public DonanteServiceImplem() {
        this.mockData = List.of(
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

    @Override
    public List<DonanteDto> obtenerDontantes(Long numPag, String query, TipoDonante tipoDonante) {
        if (numPag == null || numPag < 1) {
            numPag = 1L;
        }
        
        List<DonanteDto> filtered = getFilteredData(query, tipoDonante);
        
        int fromIndex = (int) ((numPag - 1) * PAGE_SIZE);
        if (fromIndex >= filtered.size()) {
            return List.of();
        }
        
        int toIndex = Math.min(fromIndex + PAGE_SIZE, filtered.size());
        return filtered.subList(fromIndex, toIndex);
    }
    
    @Override
    public int obtenerTotalPaginas(String query, TipoDonante tipoDonante) {
        List<DonanteDto> filtered = getFilteredData(query, tipoDonante);
        return (int) Math.ceil((double) filtered.size() / PAGE_SIZE);
    }
    
    @Override
    public DonanteDto obtenerDonantePorId(Long id) {
        return mockData.stream()
            .filter(d -> d.id().equals(id))
            .findFirst()
            .orElse(null);
    }

    private List<DonanteDto> getFilteredData(String query, TipoDonante tipoDonante) {
        return mockData.stream()
            .filter(d -> {
                boolean matchesQuery = true;
                if (query != null && !query.trim().isEmpty()) {
                    String q = query.toLowerCase(java.util.Locale.ROOT);
                    String name = d.nombre() != null ? d.nombre().toLowerCase(java.util.Locale.ROOT) : "";
                    String surname = d.apellido() != null ? d.apellido().toLowerCase(java.util.Locale.ROOT) : "";
                    String reason = d.razonSocial() != null ? d.razonSocial().toLowerCase(java.util.Locale.ROOT) : "";
                    matchesQuery = name.contains(q) || surname.contains(q) || reason.contains(q);
                }
                boolean matchesTipo = true;
                if (tipoDonante != null) {
                    matchesTipo = d.tipoDonante() == tipoDonante;
                }
                return matchesQuery && matchesTipo;
            })
            .toList();
    }
}
