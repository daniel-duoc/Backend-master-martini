package cl.mastermartini.notificaciones.security;

import io.jsonwebtoken.JwtException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

import jakarta.servlet.FilterChain;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JwtAuthenticationFilterTest {

    private JwtService jwtService;
    private JwtAuthenticationFilter filtro;

    private MockHttpServletRequest request;
    private MockHttpServletResponse response;
    private FilterChain filterChain;

    @BeforeEach
    void configurar() {

        SecurityContextHolder.clearContext();

        jwtService = mock(JwtService.class);

        filtro = new JwtAuthenticationFilter(jwtService);

        request = new MockHttpServletRequest(
                "GET", "/api/recetas"
        );

        request.setServletPath("/api/recetas");

        response = new MockHttpServletResponse();

        filterChain = mock(FilterChain.class);
    }

    @AfterEach
    void limpiar() {
        SecurityContextHolder.clearContext();
    }

    // PU-FILTRO-REC-01
    @Test
    void continuarSinCabeceraAuthorization() throws Exception {

        filtro.doFilter(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtService);

        assertNull(
                SecurityContextHolder.getContext()
                        .getAuthentication()
        );
    }

    // PU-FILTRO-REC-02
    @Test
    void aceptarTokenValido() throws Exception {

        request.addHeader(
                "Authorization", "Bearer token-valido"
        );

        when(jwtService.obtenerUsuarioId("token-valido"))
                .thenReturn(1L);

        filtro.doFilter(request, response, filterChain);

        var autenticacion = SecurityContextHolder
                .getContext().getAuthentication();

        assertNotNull(autenticacion);
        assertTrue(autenticacion.isAuthenticated());
        assertEquals("1", autenticacion.getName());

        verify(filterChain).doFilter(request, response);
    }

    // PU-FILTRO-REC-03
    @Test
    void asignarRolUser() throws Exception {

        request.addHeader(
                "Authorization", "Bearer token-valido"
        );

        when(jwtService.obtenerUsuarioId("token-valido"))
                .thenReturn(1L);

        filtro.doFilter(request, response, filterChain);

        var autenticacion = SecurityContextHolder
                .getContext().getAuthentication();

        assertEquals(1, autenticacion.getAuthorities().size());

        assertTrue(
                autenticacion.getAuthorities()
                        .stream()
                        .anyMatch(rol ->
                                rol.getAuthority()
                                        .equals("ROLE_USER"))
        );
    }

    // PU-FILTRO-REC-04
    @Test
    void rechazarTokenInvalido() throws Exception {

        request.addHeader(
                "Authorization", "Bearer token-invalido"
        );

        when(jwtService.obtenerUsuarioId("token-invalido"))
                .thenThrow(new JwtException("Token invalido"));

        filtro.doFilter(request, response, filterChain);

        assertEquals(401, response.getStatus());

        assertNull(
                SecurityContextHolder.getContext()
                        .getAuthentication()
        );

        verifyNoInteractions(filterChain);
    }

    // PU-FILTRO-REC-05
    @Test
    void rechazarTokenExpirado() throws Exception {

        request.addHeader(
                "Authorization", "Bearer token-expirado"
        );

        when(jwtService.obtenerUsuarioId("token-expirado"))
                .thenThrow(new JwtException("Token expirado"));

        filtro.doFilter(request, response, filterChain);

        assertEquals(401, response.getStatus());

        verifyNoInteractions(filterChain);
    }

    // PU-FILTRO-REC-06
    @Test
    void rechazarTokenVacio() throws Exception {

        request.addHeader("Authorization", "Bearer ");

        when(jwtService.obtenerUsuarioId(""))
                .thenThrow(new IllegalArgumentException());

        filtro.doFilter(request, response, filterChain);

        assertEquals(401, response.getStatus());

        verifyNoInteractions(filterChain);
    }

    // PU-FILTRO-REC-07
    @Test
    void ignorarAutenticacionBasic() throws Exception {

        request.addHeader(
                "Authorization", "Basic credenciales"
        );

        filtro.doFilter(request, response, filterChain);

        verifyNoInteractions(jwtService);

        verify(filterChain).doFilter(request, response);

        assertNull(
                SecurityContextHolder.getContext()
                        .getAuthentication()
        );
    }

    // PU-FILTRO-REC-08
    @Test
    void aceptarBearerEnMinusculas() throws Exception {

        request.addHeader(
                "Authorization", "bearer token-valido"
        );

        when(jwtService.obtenerUsuarioId("token-valido"))
                .thenReturn(2L);

        filtro.doFilter(request, response, filterChain);

        var autenticacion = SecurityContextHolder
                .getContext().getAuthentication();

        assertNotNull(autenticacion);
        assertEquals("2", autenticacion.getName());

        verify(filterChain).doFilter(request, response);
    }

    // PU-FILTRO-REC-09
    @Test
    void validarTokenUnaSolaVez() throws Exception {

        request.addHeader(
                "Authorization", "Bearer token-valido"
        );

        when(jwtService.obtenerUsuarioId("token-valido"))
                .thenReturn(1L);

        filtro.doFilter(request, response, filterChain);

        verify(jwtService, times(1))
                .obtenerUsuarioId("token-valido");

        verifyNoMoreInteractions(jwtService);
    }

    // PU-FILTRO-REC-10
    @Test
    void rechazarIdentificadorInvalido() throws Exception {

        request.addHeader(
                "Authorization", "Bearer token-id-invalido"
        );

        when(jwtService.obtenerUsuarioId("token-id-invalido"))
                .thenThrow(new IllegalArgumentException(
                        "Identificador invalido"
                ));

        filtro.doFilter(request, response, filterChain);

        assertEquals(401, response.getStatus());

        verifyNoInteractions(filterChain);
    }

    // PU-FILTRO-REC-11
    @Test
    void limpiarAutenticacionAnteriorAnteTokenInvalido()
            throws Exception {

        var autenticacionAnterior =
                new org.springframework.security.authentication
                        .UsernamePasswordAuthenticationToken(
                        "99",
                        null,
                        java.util.List.of()
                );

        SecurityContextHolder.getContext()
                .setAuthentication(autenticacionAnterior);

        request.addHeader(
                "Authorization", "Bearer token-invalido"
        );

        when(jwtService.obtenerUsuarioId("token-invalido"))
                .thenThrow(new JwtException("Token invalido"));

        filtro.doFilter(request, response, filterChain);

        assertNull(
                SecurityContextHolder.getContext()
                        .getAuthentication()
        );

        assertEquals(401, response.getStatus());

        verifyNoInteractions(filterChain);
    }

    // PU-FILTRO-REC-12
    @Test
    void noAlmacenarTokenComoCredencial() throws Exception {

        request.addHeader(
                "Authorization", "Bearer token-valido"
        );

        when(jwtService.obtenerUsuarioId("token-valido"))
                .thenReturn(1L);

        filtro.doFilter(request, response, filterChain);

        var autenticacion = SecurityContextHolder
                .getContext().getAuthentication();

        assertNotNull(autenticacion);
        assertNull(autenticacion.getCredentials());
    }
}
