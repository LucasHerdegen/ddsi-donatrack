package com.donatrack.serviciologistica.repositories.implem;

import com.donatrack.serviciologistica.domain.transportes.Camion;
import com.donatrack.serviciologistica.repositories.CamionRepository;
import dev.morphia.Datastore;
import dev.morphia.query.MorphiaCursor;
import dev.morphia.query.filters.Filters;
import org.bson.types.ObjectId;
import com.donatrack.serviciologistica.dtos.camiones.CamionQuery;
import dev.morphia.query.FindOptions;
import dev.morphia.query.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
@edu.umd.cs.findbugs.annotations.SuppressFBWarnings({"EI_EXPOSE_REP", "EI_EXPOSE_REP2"})
public class CamionRepositoryImplem implements CamionRepository {


    private final Datastore datastore;

    public CamionRepositoryImplem(Datastore datastore) {
        this.datastore = datastore;
    }

    @Override
    public List<Camion> getCamionesDisponibles() {
        List<Camion> camiones = new ArrayList<>();

        try (MorphiaCursor<Camion> cursor = datastore.find(Camion.class).iterator())
        {
            while (cursor.hasNext())
                camiones.add(cursor.next());
        }

        return camiones;
    }

    @Override
    public Camion getCamionPorId(ObjectId id) {
        return datastore.find(Camion.class).filter(Filters.eq("_id", id)).first();
    }

    @Override
    public void guardarCamion(Camion camion) {
        datastore.save(camion);
    }

    @Override
    public void eliminarCamion(Camion camion) {
        datastore.delete(camion);
    }

    @Override
    public List<Camion> getCamiones() {
        return datastore.find(Camion.class).stream().toList();
    }

    @Override
    public Page<Camion> getCamiones(Pageable pageable) {
        return getCamiones(new CamionQuery(), pageable);
    }

    @Override
    public Page<Camion> getCamiones(CamionQuery query, Pageable pageable) {
        FindOptions options = new FindOptions();
        if (pageable != null && pageable.isPaged()) {
            options.skip((int) pageable.getOffset())
                    .limit(pageable.getPageSize());
        }

        Query<Camion> morphiaQuery = datastore.find(Camion.class, options);
        if (query != null && query.getPatente() != null && !query.getPatente().isBlank()) {
            morphiaQuery = morphiaQuery.filter(Filters.regex("patente", query.getPatente()).caseInsensitive());
        }

        long total = morphiaQuery.count();
        if (pageable == null || pageable.isUnpaged()) {
            List<Camion> camiones = morphiaQuery.stream().toList();
            return new PageImpl<>(camiones, Pageable.unpaged(), total);
        }

        List<Camion> camiones = new ArrayList<>();
        try (MorphiaCursor<Camion> cursor = morphiaQuery.iterator()) {
            while (cursor.hasNext()) {
                camiones.add(cursor.next());
            }
        }

        return new PageImpl<>(camiones, pageable, total);
    }
}
