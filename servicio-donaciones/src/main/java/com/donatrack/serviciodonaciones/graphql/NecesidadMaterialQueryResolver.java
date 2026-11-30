package com.donatrack.serviciodonaciones.graphql;

import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialDto;
import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialQueryDto;
import com.donatrack.serviciodonaciones.services.NecesidadMaterialService;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
public class NecesidadMaterialQueryResolver {

    private final NecesidadMaterialService necesidadMaterialService;

    public NecesidadMaterialQueryResolver(NecesidadMaterialService necesidadMaterialService) {
        this.necesidadMaterialService = necesidadMaterialService;
    }

    @QueryMapping
    public List<NecesidadMaterialDto> necesidadesPorEntidad(
            @Argument Long entidadId,
            @Argument Boolean esUrgente,
            @Argument Boolean esRecurrente,
            @Argument Integer page,
            @Argument Integer size
    ) {
        NecesidadMaterialQueryDto query = NecesidadMaterialQueryDto.builder()
                .esUrgente(esUrgente)
                .esRecurrente(esRecurrente)
                .page(page)
                .size(size)
                .build();
        return necesidadMaterialService.getNecesidadesPorEntidad(entidadId, query);
    }
}
