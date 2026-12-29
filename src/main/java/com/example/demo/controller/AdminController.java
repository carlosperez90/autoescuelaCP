package com.example.demo.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.model.Rol;
import com.example.demo.model.Usuario;
import com.example.demo.repository.UsuarioRepository;

@Controller
@RequestMapping("/admin")
public class AdminController {

	private final UsuarioRepository usuarioRepository;

	public AdminController(UsuarioRepository usuarioRepository) {
		this.usuarioRepository = usuarioRepository;
	}

	@GetMapping("/usuarios")
	public String usuarios(Authentication authentication, Model model) {
		model.addAttribute("username", authentication.getName());
		model.addAttribute("isAdmin", authentication.getAuthorities().stream()
				.anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
		model.addAttribute("usuarios", usuarioRepository.findAllByOrderByIdAsc());
		model.addAttribute("roles", Rol.values());
		return "usuarios";
	}

	@PostMapping("/usuarios/{id}/rol")
	public String cambiarRol(@PathVariable Long id, @RequestParam Rol rol, Authentication authentication) {
		Usuario usuario = usuarioRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
		if (usuario.getUsername().equals(authentication.getName()) && rol != Rol.ADMIN) {
			return "redirect:/admin/usuarios?error=propio-rol";
		}
		if (rol != Rol.ADMIN && usuario.getRol() == Rol.ADMIN && usuarioRepository.countByRol(Rol.ADMIN) <= 1) {
			return "redirect:/admin/usuarios?error=ultimo-admin";
		}
		usuario.setRol(rol);
		usuarioRepository.save(usuario);
		return "redirect:/admin/usuarios?ok=rol-actualizado";
	}
}
