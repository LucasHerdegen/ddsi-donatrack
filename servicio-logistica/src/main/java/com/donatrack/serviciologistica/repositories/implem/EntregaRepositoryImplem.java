package com.donatrack.serviciologistica.repositories.implem;

import com.donatrack.serviciologistica.domain.entregas.Entrega;
import com.donatrack.serviciologistica.domain.entregas.EntregaDiaria;
import com.donatrack.serviciologistica.repositories.EntregasRepository;
import dev.morphia.Datastore;
import dev.morphia.query.MorphiaCursor;
import dev.morphia.query.filters.Filters;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;

@Repository
@SuppressFBWarnings({"EI_EXPOSE_REP", "EI_EXPOSE_REP2"})
public class EntregaRepositoryImplem implements EntregasRepository {

    private final Datastore datastore;

    public EntregaRepositoryImplem(Datastore datastore) {
        this.datastore = datastore;
    }

    @Override
    public EntregaDiaria getEntregaDiaria(ObjectId id) {
        return datastore.find(EntregaDiaria.class).filter(Filters.eq("_id", id)).first();
    }

    @Override
    public EntregaDiaria getEntregaDiariaByEntregaId(Long entregaId) {
        Document filtro = new Document("$or", List.of(
                new Document("paradas.entrega.$id", entregaId),
                new Document("entregas._id", entregaId)
        ));
        return datastore.find(EntregaDiaria.class, filtro).first();
    }

    @Override
    public List<EntregaDiaria> getEntregasDiarias(LocalDate fecha) {
        return datastore.find(EntregaDiaria.class)
                .filter(
                        Filters.gte("fechaEntrega", fecha),
                        Filters.lt("fechaEntrega", fecha.plusDays(1))
                )
                .stream()
                .toList();
    }

    @Override
    public List<EntregaDiaria> getEntregasDiarias() {
        return datastore.find(EntregaDiaria.class)
                .stream()
                .toList();
    }

    @Override
    public Entrega getEntrega(Long id) {
        if (id == null) {
            return null;
        }
        return datastore.find(Entrega.class).filter(Filters.eq("_id", id)).first();
    }

    @Override
    public Entrega getEntregaPorCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return null;
        }
        return datastore.find(Entrega.class).filter(Filters.eq("codigo", codigo.trim())).first();
    }

    @Override
    public void guardarEntregaDiaria(EntregaDiaria entregaDiaria) {
        datastore.save(entregaDiaria);
    }

    @Override
    public List<Entrega> getEntregas() {
        List<Entrega> entregas = new ArrayList<>();

        try (MorphiaCursor<Entrega> cursor = datastore.find(Entrega.class).iterator())
        {
            while (cursor.hasNext())
                entregas.add(cursor.next());
        }

        return entregas;
    }


    @Override
    public List<Entrega> getEntregas(Predicate<? super Entrega> predicate) {
        return this.getEntregas().stream().filter(predicate).toList();
    }

    @Override
    public void guardarEntrega(Entrega entrega) {
        datastore.save(entrega);
    }
}
