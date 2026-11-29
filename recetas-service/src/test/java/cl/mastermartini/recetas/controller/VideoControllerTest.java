package cl.mastermartini.recetas.controller;

import cl.mastermartini.recetas.config.SecurityConfig;
import cl.mastermartini.recetas.dto.*;
import cl.mastermartini.recetas.model.NivelDificultad;
import cl.mastermartini.recetas.security.JwtService;
import cl.mastermartini.recetas.service.VideoService;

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

@WebMvcTest(VideoController.class)
@Import(SecurityConfig.class)
class VideoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private VideoService service;

    @MockitoBean
    private JwtService jwtService;

    private static final String URL = "/api/videos";

    private static final NivelDificultad NIVEL =
            NivelDificultad.values()[0];

    private VideoResponse video() {

        return new VideoResponse(
                "video-01",
                "Tecnicas de chocolate",
                new CategoriaResponse(
                        1L, "Chocolateria", "chocolateria"
                ),
                NIVEL,
                "abcdefghijk",
                "tecnicas chocolate"
        );
    }

    // REST-VID-01
    @Test
    @WithMockUser(roles = "USER")
    void listarVideosCorrectamente() throws Exception {

        when(service.listarVideos(any()))
                .thenReturn(List.of(video()));

        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id")
                        .value("video-01"))
                .andExpect(jsonPath("$[0].titulo")
                        .value("Tecnicas de chocolate"));

        verify(service).listarVideos(
                new FiltroContenidoRequest(null, null, null)
        );
    }

    // REST-VID-02
    @Test
    @WithMockUser(roles = "USER")
    void devolverListaVacia() throws Exception {

        when(service.listarVideos(any()))
                .thenReturn(List.of());

        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    // REST-VID-03
    @Test
    @WithMockUser(roles = "USER")
    void filtrarPorCategoria() throws Exception {

        when(service.listarVideos(any()))
                .thenReturn(List.of(video()));

        mockMvc.perform(get(URL)
                        .param("categoria", "chocolateria"))
                .andExpect(status().isOk());

        verify(service).listarVideos(
                new FiltroContenidoRequest(
                        "chocolateria", null, null
                )
        );
    }

    // REST-VID-04
    @Test
    @WithMockUser(roles = "USER")
    void filtrarPorTitulo() throws Exception {

        when(service.listarVideos(any()))
                .thenReturn(List.of(video()));

        mockMvc.perform(get(URL)
                        .param("buscar", "chocolate"))
                .andExpect(status().isOk());

        verify(service).listarVideos(
                new FiltroContenidoRequest(
                        null, "chocolate", null
                )
        );
    }

    // REST-VID-05
    @Test
    @WithMockUser(roles = "USER")
    void filtrarPorNivel() throws Exception {

        when(service.listarVideos(any()))
                .thenReturn(List.of(video()));

        mockMvc.perform(get(URL)
                        .param("nivel", NIVEL.name()))
                .andExpect(status().isOk());

        verify(service).listarVideos(
                new FiltroContenidoRequest(
                        null, null, NIVEL
                )
        );
    }

    // REST-VID-06
    @Test
    @WithMockUser(roles = "USER")
    void combinarFiltros() throws Exception {

        when(service.listarVideos(any()))
                .thenReturn(List.of(video()));

        mockMvc.perform(get(URL)
                        .param("categoria", "chocolateria")
                        .param("buscar", "chocolate")
                        .param("nivel", NIVEL.name()))
                .andExpect(status().isOk());

        verify(service).listarVideos(
                new FiltroContenidoRequest(
                        "chocolateria", "chocolate", NIVEL
                )
        );
    }

    // REST-VID-07
    @Test
    @WithMockUser(roles = "USER")
    void normalizarFiltros() throws Exception {

        when(service.listarVideos(any()))
                .thenReturn(List.of(video()));

        mockMvc.perform(get(URL)
                        .param("categoria", " CHOCOLATERIA ")
                        .param("buscar", " chocolate "))
                .andExpect(status().isOk());

        verify(service).listarVideos(
                new FiltroContenidoRequest(
                        "chocolateria", "chocolate", null
                )
        );
    }

    // REST-VID-08
    @Test
    @WithMockUser(roles = "USER")
    void rechazarCategoriaInvalida() throws Exception {

        mockMvc.perform(get(URL)
                        .param("categoria", "chocolate!!!"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    // REST-VID-09
    @Test
    @WithMockUser(roles = "USER")
    void rechazarCategoriaDemasiadoLarga() throws Exception {

        mockMvc.perform(get(URL)
                        .param("categoria", "a".repeat(101)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    // REST-VID-10
    @Test
    @WithMockUser(roles = "USER")
    void rechazarBusquedaDemasiadoLarga() throws Exception {

        mockMvc.perform(get(URL)
                        .param("buscar", "a".repeat(256)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    // REST-VID-11
    @Test
    @WithMockUser(roles = "USER")
    void rechazarNivelInvalido() throws Exception {

        mockMvc.perform(get(URL)
                        .param("nivel", "INEXISTENTE"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    // REST-VID-12
    @Test
    @WithMockUser(roles = "USER")
    void obtenerDetalleVideo() throws Exception {

        when(service.obtenerVideo("video-01"))
                .thenReturn(video());

        mockMvc.perform(get(URL + "/video-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id")
                        .value("video-01"))
                .andExpect(jsonPath("$.youtubeId")
                        .value("abcdefghijk"))
                .andExpect(jsonPath("$.busquedaVideo")
                        .value("tecnicas chocolate"));

        verify(service).obtenerVideo("video-01");
    }

    // REST-VID-13
    @Test
    @WithMockUser(roles = "USER")
    void devolver404VideoInexistente() throws Exception {

        when(service.obtenerVideo("inexistente"))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Video no encontrado"
                ));

        mockMvc.perform(get(URL + "/inexistente"))
                .andExpect(status().isNotFound());
    }

    // REST-VID-14
    @Test
    void rechazarListadoSinAutenticacion() throws Exception {

        mockMvc.perform(get(URL))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(service);
    }

    // REST-VID-15
    @Test
    void rechazarDetalleSinAutenticacion() throws Exception {

        mockMvc.perform(get(URL + "/video-01"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(service);
    }

    // REST-VID-16
    @Test
    @WithMockUser(roles = "INTERNAL")
    void rechazarRolIncorrecto() throws Exception {

        mockMvc.perform(get(URL))
                .andExpect(status().isForbidden());

        verifyNoInteractions(service);
    }
}
