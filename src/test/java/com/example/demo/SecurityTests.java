package com.example.demo;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.example.demo.model.Rol;
import com.example.demo.repository.UsuarioRepository;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private UsuarioRepository usuarioRepository;

	@Test
	void loginPageIsPublic() throws Exception {
		mockMvc.perform(get("/login")).andExpect(status().isOk()).andExpect(view().name("login"));
	}

	@Test
	void homeRequiresAuthentication() throws Exception {
		mockMvc.perform(get("/")).andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/login"));
	}

	@Test
	void seededUserCanLogIn() throws Exception {
		ResultActions result = mockMvc.perform(post("/login").with(csrf()).param("username", "usuario").param("password", "usuario123"));
		result.andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/"));
	}

	@Test
	void wrongPasswordRedirectsBackToLogin() throws Exception {
		mockMvc.perform(post("/login").with(csrf()).param("username", "usuario").param("password", "incorrecta"))
				.andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login?error"));
	}

	@Test
	void registerPageIsPublic() throws Exception {
		mockMvc.perform(get("/registro")).andExpect(status().isOk()).andExpect(view().name("registro"));
	}

	@Test
	void registerCreatesUserThatCanLogIn() throws Exception {
		mockMvc.perform(post("/registro").with(csrf())
				.param("username", "nuevoAlumno").param("password", "nuevo123").param("passwordConfirm", "nuevo123"))
				.andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login?registro=ok"));

		var creado = usuarioRepository.findByUsername("nuevoAlumno").orElseThrow();
		org.junit.jupiter.api.Assertions.assertEquals(Rol.USER, creado.getRol());
		org.junit.jupiter.api.Assertions.assertTrue(creado.isEnabled());
		org.junit.jupiter.api.Assertions.assertFalse(creado.getPassword().equals("nuevo123"));

		mockMvc.perform(post("/login").with(csrf()).param("username", "nuevoAlumno").param("password", "nuevo123"))
				.andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/"));
	}

	@Test
	void registerDuplicateUsernameShowsError() throws Exception {
		mockMvc.perform(post("/registro").with(csrf())
				.param("username", "usuario").param("password", "nuevo123").param("passwordConfirm", "nuevo123"))
				.andExpect(status().isOk()).andExpect(view().name("registro")).andExpect(model().attributeExists("error"));
	}

	@Test
	void registerMismatchedPasswordsShowsError() throws Exception {
		mockMvc.perform(post("/registro").with(csrf())
				.param("username", "otroAlumno").param("password", "nuevo123").param("passwordConfirm", "distinta"))
				.andExpect(status().isOk()).andExpect(view().name("registro")).andExpect(model().attributeExists("error"));
	}

	@Test
	void adminUserListIsForbiddenForRegularUser() throws Exception {
		mockMvc.perform(get("/admin/usuarios").with(user("usuario"))).andExpect(status().isForbidden());
	}

	@Test
	void adminUserListIsAccessibleForAdmin() throws Exception {
		mockMvc.perform(get("/admin/usuarios").with(user("admin").authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
				.andExpect(status().isOk())
				.andExpect(view().name("usuarios")).andExpect(model().attributeExists("usuarios"));
	}

	@Test
	void adminCanChangeUserRole() throws Exception {
		var usuario = usuarioRepository.findByUsername("usuario").orElseThrow();
		try {
			mockMvc.perform(post("/admin/usuarios/" + usuario.getId() + "/rol")
					.with(user("admin").authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))).with(csrf())
					.param("rol", "ADMIN"))
					.andExpect(status().is3xxRedirection())
					.andExpect(redirectedUrl("/admin/usuarios?ok=rol-actualizado"));
			org.junit.jupiter.api.Assertions.assertEquals(Rol.ADMIN,
					usuarioRepository.findById(usuario.getId()).orElseThrow().getRol());
		} finally {
			var restaurado = usuarioRepository.findById(usuario.getId()).orElseThrow();
			restaurado.setRol(Rol.USER);
			usuarioRepository.save(restaurado);
		}
	}

	@Test
	void perfilRequiresAuthentication() throws Exception {
		mockMvc.perform(get("/perfil")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login"));
	}

	@Test
	void perfilShowsUserDataForRegularUser() throws Exception {
		mockMvc.perform(get("/perfil").with(user("usuario")))
				.andExpect(status().isOk()).andExpect(view().name("perfil"))
				.andExpect(model().attributeExists("usuario"))
				.andExpect(model().attribute("isAdmin", false));
	}

	@Test
	void perfilShowsRoleForAdmin() throws Exception {
		mockMvc.perform(get("/perfil").with(user("admin").authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
				.andExpect(status().isOk()).andExpect(view().name("perfil"))
				.andExpect(model().attributeExists("usuario"))
				.andExpect(model().attribute("isAdmin", true));
	}

	@Test
	void adminCannotDemoteSelf() throws Exception {
		var admin = usuarioRepository.findByUsername("admin").orElseThrow();
		mockMvc.perform(post("/admin/usuarios/" + admin.getId() + "/rol")
				.with(user("admin").authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))).with(csrf())
				.param("rol", "USER"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/admin/usuarios?error=propio-rol"));
		org.junit.jupiter.api.Assertions.assertEquals(Rol.ADMIN,
				usuarioRepository.findById(admin.getId()).orElseThrow().getRol());
	}
}
