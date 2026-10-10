package com.donatrack.frontend.services.implems;

import com.donatrack.frontend.dto.vistas.DonacionDto;
import com.donatrack.frontend.forms.DonacionForm;
import com.donatrack.frontend.services.DonacionService;
import org.springframework.stereotype.Service;

import java.util.List;
import com.donatrack.frontend.dto.api.donaciones.DonacionSegmentadaDto;
import com.donatrack.frontend.dto.vistas.RankingAlgoritmoDto;
import com.donatrack.frontend.mocks.DatosDeEjemplo;

/*
Q: ¿Por que existe DonacionService y DonacionesService?
A: Donacion Services es una clase encargada de la gestión de las donaciones (creación, obtencion, etc)
Donaciones service es una clase que tiene multiples responsabilidades haciendo teniendo una baja cohesión.
Lo recomendable es eliminar romper separar cada responsabilidad que tiene la clase donaciones service en una clase.
Realizar esto va a tener un impacto directo en la mantenibilidad.
                                                                        Saludos, LFC.
 */
@Service
public class DonacionServiceImplem implements DonacionService {



    @Override
    public void crearDonacion(DonacionForm donacionForm) {

    }

    @Override
    public DonacionDto obtenerDonaciones() {
        return null;
    }

    private static final int PAGE_SIZE = 6;

    @Override
    public List<DonacionSegmentadaDto> obtenerDonacionesPendientesAsignacion(Long numPag) {
        if (numPag == null || numPag < 1) {
            numPag = 1L;
        }
        
        List<DonacionSegmentadaDto> data = DatosDeEjemplo.donacionesSegmentadasPendientes();
        
        int fromIndex = (int) ((numPag - 1) * PAGE_SIZE);
        if (fromIndex >= data.size()) {
            return List.of();
        }
        
        int toIndex = Math.min(fromIndex + PAGE_SIZE, data.size());
        return data.subList(fromIndex, toIndex);
    }

    @Override
    public int obtenerTotalPaginasDonacionesPendientesAsignacion() {
        return (int) Math.ceil((double) DatosDeEjemplo.donacionesSegmentadasPendientes().size() / PAGE_SIZE);
    }

    @Override
    public List<DonacionSegmentadaDto> obtenerDonacionesEnDeposito(Long numPag) {
        if (numPag == null || numPag < 1) {
            numPag = 1L;
        }
        
        List<DonacionSegmentadaDto> data = DatosDeEjemplo.donacionesSegmentadasEnDeposito();
        
        int fromIndex = (int) ((numPag - 1) * PAGE_SIZE);
        if (fromIndex >= data.size()) {
            return List.of();
        }
        
        int toIndex = Math.min(fromIndex + PAGE_SIZE, data.size());
        return data.subList(fromIndex, toIndex);
    }

    @Override
    public int obtenerTotalPaginasDonacionesEnDeposito() {
        return (int) Math.ceil((double) DatosDeEjemplo.donacionesSegmentadasEnDeposito().size() / PAGE_SIZE);
    }

    @Override
    public List<RankingAlgoritmoDto> obtenerRankingAlgoritmos(Long donacionSegmentadaId) {
        return DatosDeEjemplo.rankingAlgoritmos(donacionSegmentadaId);
    }

    @Override
    public void marcarDonacionComoVencida(Long id) {
        DatosDeEjemplo.removerDonacionEnDeposito(id);
    }
}
