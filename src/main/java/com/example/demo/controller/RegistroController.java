package com.example.demo.controller;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.example.demo.model.Rol;
import com.example.demo.model.Usuario;
import com.example.demo.repository.UsuarioRepository;

@Controller
public class RegistroController {

	private final UsuarioRepository usuarioRepository;
	private final PasswordEncoder passwordEncoder;

	public RegistroController(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
		this.usuarioRepository = usuarioRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@GetMapping("/registro")
	public String registroForm(Authentication authentication, Model model) {
		if (isAuthenticated(authentication)) {
			return "redirect:/";
		}
		model.addAttribute("form", new RegistroForm());
		return "registro";
	}

	@PostMapping("/registro")
	public String registro(@ModelAttribute("form") RegistroForm form, Model model) {
		String error = validar(form);
		if (error == null && usuarioRepository.existsByUsername(form.getUsername().trim())) {
			error = "Ese nombre de usuario ya está en uso. Elige otro.";
		}
		if (error != null) {
			model.addAttribute("error", error);
			return "registro";
		}
		Usuario usuario = new Usuario(form.getUsername().trim(), passwordEncoder.encode(form.getPassword()), Rol.USER);
		usuarioRepository.save(usuario);
		return "redirect:/login?registro=ok";
	}

	private boolean isAuthenticated(Authentication authentication) {
		return authentication != null && authentication.isAuthenticated()
				&& !(authentication instanceof AnonymousAuthenticationToken);
	}

	private String validar(RegistroForm form) {
		if (form.getUsername() == null || form.getUsername().trim().length() < 3) {
			return "El nombre de usuario debe tener al menos 3 caracteres.";
		}
		if (form.getPassword() == null || form.getPassword().length() < 4) {
			return "La contraseña debe tener al menos 4 caracteres.";
		}
		if (!form.getPassword().equals(form.getPasswordConfirm())) {
			return "Las contraseñas no coinciden.";
		}
		return null;
	}
}
