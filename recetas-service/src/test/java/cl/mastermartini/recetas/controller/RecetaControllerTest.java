package cl.mastermartini.recetas.controller;

import cl.mastermartini.recetas.config.SecurityConfig;
import cl.mastermartini.recetas.dto.*;
import cl.mastermartini.recetas.model.NivelDificultad;
import cl.mastermartini.recetas.security.JwtService;
import cl.mastermartini.recetas.service.RecetaService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RecetaController.class)
@Import(SecurityConfig.class)
class RecetaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RecetaService service;

    @MockitoBean
    private JwtService jwtService;

    private static final String URL = "/api/recetas";

    private static final NivelDificultad NIVEL =
            NivelDificultad.values()[0];

    private CategoriaResponse categoria() {

        return new CategoriaResponse(
                1L, "Pasteleria", "pasteleria"
        );
    }

    private RecetaResumenResponse resumen() {

        return new RecetaResumenResponse(
                "receta-01",
                "Torta de chocolate",
                categoria(),
                NIVEL,
                "https://example.com/torta.jpg",
                "torta chocolate"
        );
    }

    private RecetaDetalleResponse detalle() {

        return new RecetaDetalleResponse(
                "receta-01",
                "Torta de chocolate",
                categoria(),
                NIVEL,
                "https://example.com/torta.jpg",
                "torta chocolate",
                List.of("Harina", "Chocolate"),
                List.of("Mezclar", "Hornear")
        );
    }

    // REST-REC-01
    @Test
    @WithMockUser(roles = "USER")
    void listarRecetasCorrectamente() throws Exception {

        when(service.listarRecetas(any()))
                .thenReturn(List.of(resumen()));

        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id")
                        .value("receta-01"))
                .andExpect(jsonPath("$[0].titulo")
                        .value("Torta de chocolate"));

        verify(service).listarRecetas(
                new FiltroContenidoRequest(null, null, null)
        );
    }

    // REST-REC-02
    @Test
    @WithMockUser(roles = "USER")
    void devolverListaVacia() throws Exception {

        when(service.listarRecetas(any()))
                .thenReturn(List.of());

        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    // REST-REC-03
    @Test
    @WithMockUser(roles = "USER")
    void filtrarPorCategoria() throws Exception {

        when(service.listarRecetas(any()))
                .thenReturn(List.of(resumen()));

        mockMvc.perform(get(URL)
                        .param("categoria", "pasteleria"))
                .andExpect(status().isOk());

        verify(service).listarRecetas(
                new FiltroContenidoRequest(
                        "pasteleria", null, null
                )
        );
    }

    // REST-REC-04
    @Test
    @WithMockUser(roles = "USER")
    void filtrarPorTitulo() throws Exception {

        when(service.listarRecetas(any()))
                .thenReturn(List.of(resumen()));

        mockMvc.perform(get(URL)
                        .param("buscar", "chocolate"))
                .andExpect(status().isOk());

        verify(service).listarRecetas(
                new FiltroContenidoRequest(
                        null, "chocolate", null
                )
        );
    }

    // REST-REC-05
    @Test
    @WithMockUser(roles = "USER")
    void filtrarPorNivel() throws Exception {

        when(service.listarRecetas(any()))
                .thenReturn(List.of(resumen()));

        mockMvc.perform(get(URL)
                        .param("nivel", NIVEL.name()))
                .andExpect(status().isOk());

        verify(service).listarRecetas(
                new FiltroContenidoRequest(
                        null, null, NIVEL
                )
        );
    }

    // REST-REC-06
    @Test
    @WithMockUser(roles = "USER")
    void combinarFiltros() throws Exception {

        when(service.listarRecetas(any()))
                .thenReturn(List.of(resumen()));

        mockMvc.perform(get(URL)
                        .param("categoria", "pasteleria")
                        .param("buscar", "chocolate")
                        .param("nivel", NIVEL.name()))
                .andExpect(status().isOk());

        verify(service).listarRecetas(
                new FiltroContenidoRequest(
                        "pasteleria", "chocolate", NIVEL
                )
        );
    }

    // REST-REC-07
    @Test
    @WithMockUser(roles = "USER")
    void normalizarFiltros() throws Exception {

        when(service.listarRecetas(any()))
                .thenReturn(List.of(resumen()));

        mockMvc.perform(get(URL)
                        .param("categoria", " PASTELERIA ")
                        .param("buscar", " chocolate "))
                .andExpect(status().isOk());

        verify(service).listarRecetas(
                new FiltroContenidoRequest(
                        "pasteleria", "chocolate", null
                )
        );
    }

    // REST-REC-08
    @Test
    @WithMockUser(roles = "USER")
    void rechazarCategoriaInvalida() throws Exception {

        mockMvc.perform(get(URL)
                        .param("categoria", "pasteleria!!!"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    // REST-REC-09
    @Test
    @WithMockUser(roles = "USER")
    void rechazarCategoriaDemasiadoLarga() throws Exception {

        mockMvc.perform(get(URL)
                        .param("categoria", "a".repeat(101)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    // REST-REC-10
    @Test
    @WithMockUser(roles = "USER")
    void rechazarBusquedaDemasiadoLarga() throws Exception {

        mockMvc.perform(get(URL)
                        .param("buscar", "a".repeat(256)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    // REST-REC-11
    @Test
    @WithMockUser(roles = "USER")
    void rechazarNivelInvalido() throws Exception {

        mockMvc.perform(get(URL)
                        .param("nivel", "INEXISTENTE"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    // REST-REC-12
    @Test
    @WithMockUser(roles = "USER")
    void obtenerDetalleReceta() throws Exception {

        when(service.obtenerReceta("receta-01"))
                .thenReturn(detalle());

        mockMvc.perform(get(URL + "/receta-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id")
                        .value("receta-01"))
                .andExpect(jsonPath("$.ingredientes.length()")
                        .value(2))
                .andExpect(jsonPath("$.pasos.length()")
                        .value(2));

        verify(service).obtenerReceta("receta-01");
    }

    // REST-REC-13
    @Test
    @WithMockUser(roles = "USER")
    void devolver404RecetaInexistente() throws Exception {

        when(service.obtenerReceta("inexistente"))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Receta no encontrada"
                ));

        mockMvc.perform(get(URL + "/inexistente"))
                .andExpect(status().isNotFound());
    }

    // REST-REC-14
    @Test
    void rechazarListadoSinAutenticacion() throws Exception {

        mockMvc.perform(get(URL))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(service);
    }

    // REST-REC-15
    @Test
    void rechazarDetalleSinAutenticacion() throws Exception {

        mockMvc.perform(get(URL + "/receta-01"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(service);
    }

    // REST-REC-16
    @Test
    @WithMockUser(roles = "INTERNAL")
    void rechazarRolIncorrecto() throws Exception {

        mockMvc.perform(get(URL))
                .andExpect(status().isForbidden());

        verifyNoInteractions(service);
    }
}
