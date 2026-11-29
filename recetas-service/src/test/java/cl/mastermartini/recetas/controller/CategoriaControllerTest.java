package cl.mastermartini.recetas.controller;

import cl.mastermartini.recetas.config.SecurityConfig;
import cl.mastermartini.recetas.dto.CategoriaResponse;
import cl.mastermartini.recetas.security.JwtService;
import cl.mastermartini.recetas.service.CategoriaService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CategoriaController.class)
@Import(SecurityConfig.class)
class CategoriaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CategoriaService service;

    @MockitoBean
    private JwtService jwtService;

    private static final String URL =
            "/api/recetas/categorias";

    // REST-CAT-01: Listar categorias
    @Test
    @WithMockUser(roles = "USER")
    void listarCategoriasCorrectamente() throws Exception {

        when(service.listarCategorias()).thenReturn(
                List.of(
                        new CategoriaResponse(
                                1L, "Pasteleria", "pasteleria"
                        )
                )
        );

        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre")
                        .value("Pasteleria"));
    }

    // REST-CAT-02: Lista vacia
    @Test
    @WithMockUser(roles = "USER")
    void devolverListaVacia() throws Exception {

        when(service.listarCategorias())
                .thenReturn(List.of());

        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    // REST-CAT-03: Validar estructura JSON
    @Test
    @WithMockUser(roles = "USER")
    void comprobarEstructuraJson() throws Exception {

        when(service.listarCategorias()).thenReturn(
                List.of(
                        new CategoriaResponse(
                                1L, "Chocolateria", "chocolateria"
                        )
                )
        );

        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].nombre")
                        .value("Chocolateria"))
                .andExpect(jsonPath("$[0].codigo")
                        .value("chocolateria"));
    }

    // REST-CAT-04: Listar multiples categorias
    @Test
    @WithMockUser(roles = "USER")
    void listarMultiplesCategorias() throws Exception {

        when(service.listarCategorias()).thenReturn(
                List.of(
                        new CategoriaResponse(
                                1L, "Pasteleria", "pasteleria"
                        ),
                        new CategoriaResponse(
                                2L, "Panaderia", "panaderia"
                        )
                )
        );

        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    // REST-CAT-05: Verificar llamada al servicio
    @Test
    @WithMockUser(roles = "USER")
    void invocarServicioUnaVez() throws Exception {

        when(service.listarCategorias())
                .thenReturn(List.of());

        mockMvc.perform(get(URL))
                .andExpect(status().isOk());

        verify(service, times(1)).listarCategorias();
    }

    // REST-CAT-06: Rechazar usuario no autenticado
    @Test
    void rechazarSolicitudSinAutenticacion() throws Exception {

        mockMvc.perform(get(URL))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(service);
    }

    // REST-CAT-07: Rechazar rol incorrecto
    @Test
    @WithMockUser(roles = "INTERNAL")
    void rechazarRolIncorrecto() throws Exception {

        mockMvc.perform(get(URL))
                .andExpect(status().isForbidden());

        verifyNoInteractions(service);
    }

    // REST-CAT-08: Rechazar metodo POST
    @Test
    @WithMockUser(roles = "USER")
    void rechazarMetodoPost() throws Exception {

        mockMvc.perform(post(URL))
                .andExpect(status().isForbidden());

        verifyNoInteractions(service);
    }
}
