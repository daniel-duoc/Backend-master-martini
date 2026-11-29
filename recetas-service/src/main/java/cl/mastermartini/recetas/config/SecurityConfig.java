
package cl.mastermartini.recetas.config;

import cl.mastermartini.recetas.security.JwtAuthenticationFilter;
import cl.mastermartini.recetas.security.JwtService;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtService jwtService;

    public SecurityConfig(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ) throws Exception {

        http
                // Desactivar CSRF para la API REST
                .csrf(AbstractHttpConfigurer::disable)

                // Desactivar autenticacion tradicional
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)

                // No utilizar sesiones
                .sessionManagement(session -> session
                        .sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                // Configurar respuestas de seguridad
                .exceptionHandling(exception -> exception

                        .authenticationEntryPoint(
                                (request, response, error) ->
                                        response.sendError(
                                                HttpServletResponse.SC_UNAUTHORIZED,
                                                "Autenticacion requerida"
                                        )
                        )

                        .accessDeniedHandler(
                                (request, response, error) ->
                                        response.sendError(
                                                HttpServletResponse.SC_FORBIDDEN,
                                                "Acceso denegado"
                                        )
                        )
                )

                // Configurar permisos por rol
                .authorizeHttpRequests(auth -> auth

                        .dispatcherTypeMatchers(
                                DispatcherType.ERROR
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/recetas",
                                "/api/recetas/categorias",
                                "/api/recetas/*",
                                "/api/videos",
                                "/api/videos/*"
                        ).hasRole("USER")

                        // Bloquear cualquier otra solicitud
                        .anyRequest().denyAll()
                )

                // Registrar filtro JWT
                .addFilterBefore(
                        new JwtAuthenticationFilter(jwtService),
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}
