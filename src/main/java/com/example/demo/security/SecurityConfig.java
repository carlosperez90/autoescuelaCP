package com.example.demo.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	private static final String LOGIN_PATH = "/login";
	private static final String REGISTER_PATH = "/registro";
	private static final String ADMIN_PATH = "/admin/**";

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) {
		try {
			http
					.authorizeHttpRequests(auth -> auth
							.requestMatchers(LOGIN_PATH, REGISTER_PATH, "/css/**", "/js/**", "/error").permitAll()
							.requestMatchers(ADMIN_PATH).hasRole("ADMIN")
							.anyRequest().authenticated())
					.formLogin(form -> form
							.loginPage(LOGIN_PATH)
							.loginProcessingUrl(LOGIN_PATH)
							.defaultSuccessUrl("/", true)
							.failureUrl(LOGIN_PATH + "?error")
							.permitAll())
					.logout(logout -> logout
							.logoutUrl("/logout")
							.logoutSuccessUrl(LOGIN_PATH + "?logout")
							.invalidateHttpSession(true)
							.deleteCookies("JSESSIONID")
							.permitAll());
			return http.build();
		} catch (Exception ex) {
			throw new IllegalStateException("No se pudo configurar la cadena de seguridad", ex);
		}
	}
}
