package com.donatrack.frontend.services.implems;

import com.donatrack.frontend.dto.vistas.DonanteDto;
import com.donatrack.frontend.dto.vistas.MetricasDonanteDto;
import com.donatrack.frontend.services.DonanteService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.List;
import com.donatrack.frontend.dto.vistas.TipoDonante;
import com.donatrack.frontend.mocks.DatosDeEjemplo;

@Service
public class DonanteServiceImplem implements DonanteService {

    private static final int PAGE_SIZE = 6;
    private final RestClient restClient;

    public DonanteServiceImplem(@Qualifier("restClientDonaciones") RestClient restClient) {
        this.restClient = restClient;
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
        if (id == null) {
            return null;
        }
        try {
            return this.restClient.get()
                .uri("/api/donantes/{id}", id)
                .retrieve()
                .body(DonanteDto.class);
        } catch (HttpClientErrorException.NotFound e) {
            return null;
        }
    }

    @Override
    public MetricasDonanteDto obtenerMetricasDeDonante(Long donanteId) {
        return DatosDeEjemplo.metricasDonante(donanteId);
    }

    private List<DonanteDto> getFilteredData(String query, TipoDonante tipoDonante) {
        return DatosDeEjemplo.donantes().stream()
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
