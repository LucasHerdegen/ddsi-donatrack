package com.donatrack.servicioautenticacion.services.implem;

import com.donatrack.servicioautenticacion.domain.Usuario;
import com.donatrack.servicioautenticacion.repositories.UsuariosRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class UserDetailsServiceImplem implements UserDetailsService
{
  private final UsuariosRepository usuariosRepository;

  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException
  {
    Usuario usuario = this.usuariosRepository.findByUsername(username).orElse(null);
    if (usuario != null) return usuario;

    return this.usuariosRepository.findByEmail(username).orElseThrow(() -> new UsernameNotFoundException(""));
  }
}
