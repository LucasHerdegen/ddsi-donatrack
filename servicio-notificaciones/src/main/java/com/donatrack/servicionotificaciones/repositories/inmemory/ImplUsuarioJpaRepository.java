package com.donatrack.servicionotificaciones.repositories.inmemory;

import com.donatrack.servicionotificaciones.domain.Usuario;
import com.donatrack.servicionotificaciones.dto.notificaciones.TipoUser;
import com.donatrack.servicionotificaciones.repositories.UsuarioJpaRepository;
import com.donatrack.servicionotificaciones.repositories.UsuarioRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public class ImplUsuarioJpaRepository implements UsuarioRepository {

    private final UsuarioJpaRepository repository;

    public ImplUsuarioJpaRepository(UsuarioJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Usuario> findWithDayGreaterThan(int dias) {

        Instant instanteActual = new Date().toInstant();

        return repository.findAll()
                .stream()
                .filter(usuario ->
                        ChronoUnit.DAYS.between(
                                usuario.getFechaUltimaDonancion().toInstant(),
                                instanteActual
                        ) > dias
                )
                .toList();
    }

    @Override
    public Optional<Usuario> findById(TipoUser tipoUser, Long id) {

        return repository.findById(id);
        //TODO
                //.filter(usuario -> usuario.getTipoUser() == tipoUser);
    }

    @Override
    public Usuario save(Usuario usuario) {
        return repository.save(usuario);
    }

    @Override
    public Usuario saveEntidad(Usuario entidad) {
        return repository.save(entidad);
    }

    @Override
    public void delete(Usuario usuario) {
        repository.delete(usuario);
    }

}
