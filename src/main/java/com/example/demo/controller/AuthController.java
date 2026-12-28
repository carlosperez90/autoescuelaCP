package com.example.demo.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.model.Rol;
import com.example.demo.repository.UsuarioRepository;

@Controller
public class AuthController {

	private final UsuarioRepository usuarioRepository;

	public AuthController(UsuarioRepository usuarioRepository) {
		this.usuarioRepository = usuarioRepository;
	}

	@GetMapping("/login")
	public String login() {
		return "login";
	}

	@GetMapping("/")
	public String home(Authentication authentication, Model model) {
		model.addAttribute("username", authentication.getName());
		model.addAttribute("authorities", authentication.getAuthorities().stream()
				.filter(a -> a.getAuthority().startsWith("ROLE_")).toList());
		model.addAttribute("isAdmin", authentication.getAuthorities().stream()
				.anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
		return "index";
	}

	@GetMapping("/perfil")
	public String perfil(Authentication authentication, Model model) {
		var usuario = usuarioRepository.findByUsername(authentication.getName())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
		model.addAttribute("usuario", usuario);
		model.addAttribute("username", usuario.getUsername());
		model.addAttribute("isAdmin", usuario.getRol() == Rol.ADMIN);
		return "perfil";
	}
}
