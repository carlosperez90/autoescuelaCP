package com.example.demo.security;

import org.jspecify.annotations.NonNull;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.demo.repository.UsuarioRepository;

@Service
public class AppUserDetailsService implements UserDetailsService {

	private final UsuarioRepository usuarioRepository;

	public AppUserDetailsService(UsuarioRepository usuarioRepository) {
		this.usuarioRepository = usuarioRepository;
	}

	@Override
	public @NonNull UserDetails loadUserByUsername(@NonNull String username) throws UsernameNotFoundException {
		return usuarioRepository.findByUsername(username)
				.map(u -> User.builder()
						.username(u.getUsername())
						.password(u.getPassword())
						.authorities(new SimpleGrantedAuthority("ROLE_" + u.getRol().name()))
						.disabled(!u.isEnabled())
						.build())
				.orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));
	}
}
