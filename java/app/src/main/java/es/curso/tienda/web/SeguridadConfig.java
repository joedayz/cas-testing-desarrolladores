package es.curso.tienda.web;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Map;

/**
 * Autenticacion HTTP Basic con usuarios de ejemplo (solo para el curso):
 * ana/ana123 (USER), luis/luis123 (USER), admin/admin123 (ADMIN).
 */
@Configuration
public class SeguridadConfig {

    @Bean
    SecurityFilterChain cadena(HttpSecurity http) throws Exception {
        http.csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(a -> a
                        .requestMatchers("/", "/index.html", "/app.js", "/estilos.css", "/actuator/health").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/pedidos").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/pedidos/*/enviar", "/api/pedidos/*/entregar").hasRole("ADMIN")
                        .requestMatchers("/api/**").authenticated()
                        .anyRequest().denyAll())
                .httpBasic(Customizer.withDefaults());
        return http.build();
    }

    /**
     * Coste de BCrypt (por defecto 10, el valor habitual). Cada autenticacion HTTP Basic verifica la clave,
     * y esa verificacion cuesta unas decenas de milisegundos de CPU por peticion. Sirve para el ejercicio de
     * rendimiento 06-D: bajarlo SOLO para medir; en produccion no debe bajarse de 10.
     */
    @Bean
    PasswordEncoder passwordEncoder(@Value("${tienda.seguridad.coste-bcrypt:10}") int coste) {
        return new DelegatingPasswordEncoder("bcrypt", Map.of("bcrypt", new BCryptPasswordEncoder(coste)));
    }

    @Bean
    UserDetailsService usuarios(PasswordEncoder encoder) {
        return new InMemoryUserDetailsManager(
                User.withUsername("ana").password(encoder.encode("ana123")).roles("USER").build(),
                User.withUsername("luis").password(encoder.encode("luis123")).roles("USER").build(),
                User.withUsername("admin").password(encoder.encode("admin123")).roles("ADMIN").build());
    }
}
