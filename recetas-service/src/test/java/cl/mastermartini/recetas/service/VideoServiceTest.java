package cl.mastermartini.recetas.service;

import cl.mastermartini.recetas.dto.*;
import cl.mastermartini.recetas.model.*;
import cl.mastermartini.recetas.repository.VideoRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class VideoServiceTest {

    private VideoRepository repository;
    private VideoService service;
    private Video video;

    private final NivelDificultad nivel =
            NivelDificultad.values()[0];

    @BeforeEach
    void configurar() {

        repository = mock(VideoRepository.class);
        service = new VideoService(repository);

        Categoria categoria = mock(Categoria.class);

        when(categoria.getId()).thenReturn(1L);
        when(categoria.getNombre()).thenReturn("Chocolateria");
        when(categoria.getCodigo()).thenReturn("chocolateria");

        video = mock(Video.class);

        when(video.getId()).thenReturn("video-01");
        when(video.getTitulo()).thenReturn("Tecnicas de chocolate");
        when(video.getCategoria()).thenReturn(categoria);
        when(video.getNivel()).thenReturn(nivel);
        when(video.getYoutubeId()).thenReturn("abcdefghijk");
        when(video.getBusquedaVideo()).thenReturn("tecnicas chocolate");
    }

    private void comprobarListado(
            List<VideoResponse> resultado
    ) {

        assertEquals(1, resultado.size());
        assertEquals("video-01", resultado.get(0).id());
        assertEquals("Tecnicas de chocolate", resultado.get(0).titulo());
    }

    // PU-SER-VID-01
    @Test
    void listarSinFiltros() {

        when(repository.findAllByOrderByTituloAsc())
                .thenReturn(List.of(video));

        comprobarListado(service.listarVideos(
                new FiltroContenidoRequest(null, null, null)
        ));

        verify(repository).findAllByOrderByTituloAsc();
        verifyNoMoreInteractions(repository);
    }

    // PU-SER-VID-02
    @Test
    void filtrarPorCategoria() {

        when(repository.findByCategoria_CodigoOrderByTituloAsc(
                "chocolateria"
        )).thenReturn(List.of(video));

        comprobarListado(service.listarVideos(
                new FiltroContenidoRequest("chocolateria", null, null)
        ));

        verify(repository)
                .findByCategoria_CodigoOrderByTituloAsc("chocolateria");

        verifyNoMoreInteractions(repository);
    }

    // PU-SER-VID-03
    @Test
    void filtrarPorTitulo() {

        when(repository.findByTituloContainingIgnoreCaseOrderByTituloAsc(
                "chocolate"
        )).thenReturn(List.of(video));

        comprobarListado(service.listarVideos(
                new FiltroContenidoRequest(null, "chocolate", null)
        ));

        verify(repository)
                .findByTituloContainingIgnoreCaseOrderByTituloAsc("chocolate");

        verifyNoMoreInteractions(repository);
    }

    // PU-SER-VID-04
    @Test
    void filtrarPorNivel() {

        when(repository.findByNivelOrderByTituloAsc(nivel))
                .thenReturn(List.of(video));

        comprobarListado(service.listarVideos(
                new FiltroContenidoRequest(null, null, nivel)
        ));

        verify(repository).findByNivelOrderByTituloAsc(nivel);
        verifyNoMoreInteractions(repository);
    }

    // PU-SER-VID-05
    @Test
    void filtrarPorCategoriaYTitulo() {

        when(repository
                .findByCategoria_CodigoAndTituloContainingIgnoreCaseOrderByTituloAsc(
                        "chocolateria", "chocolate"
                )).thenReturn(List.of(video));

        comprobarListado(service.listarVideos(
                new FiltroContenidoRequest(
                        "chocolateria", "chocolate", null
                )
        ));

        verify(repository)
                .findByCategoria_CodigoAndTituloContainingIgnoreCaseOrderByTituloAsc(
                        "chocolateria", "chocolate"
                );

        verifyNoMoreInteractions(repository);
    }

    // PU-SER-VID-06
    @Test
    void filtrarPorCategoriaYNivel() {

        when(repository.findByCategoria_CodigoAndNivelOrderByTituloAsc(
                "chocolateria", nivel
        )).thenReturn(List.of(video));

        comprobarListado(service.listarVideos(
                new FiltroContenidoRequest(
                        "chocolateria", null, nivel
                )
        ));

        verify(repository)
                .findByCategoria_CodigoAndNivelOrderByTituloAsc(
                        "chocolateria", nivel
                );

        verifyNoMoreInteractions(repository);
    }

    // PU-SER-VID-07
    @Test
    void filtrarPorTituloYNivel() {

        when(repository
                .findByTituloContainingIgnoreCaseAndNivelOrderByTituloAsc(
                        "chocolate", nivel
                )).thenReturn(List.of(video));

        comprobarListado(service.listarVideos(
                new FiltroContenidoRequest(
                        null, "chocolate", nivel
                )
        ));

        verify(repository)
                .findByTituloContainingIgnoreCaseAndNivelOrderByTituloAsc(
                        "chocolate", nivel
                );

        verifyNoMoreInteractions(repository);
    }

    // PU-SER-VID-08
    @Test
    void aplicarTodosLosFiltros() {

        when(repository
                .findByCategoria_CodigoAndTituloContainingIgnoreCaseAndNivelOrderByTituloAsc(
                        "chocolateria", "chocolate", nivel
                )).thenReturn(List.of(video));

        comprobarListado(service.listarVideos(
                new FiltroContenidoRequest(
                        "chocolateria", "chocolate", nivel
                )
        ));

        verify(repository)
                .findByCategoria_CodigoAndTituloContainingIgnoreCaseAndNivelOrderByTituloAsc(
                        "chocolateria", "chocolate", nivel
                );

        verifyNoMoreInteractions(repository);
    }

    // PU-SER-VID-09
    @Test
    void obtenerVideoPorId() {

        when(repository.findById("video-01"))
                .thenReturn(Optional.of(video));

        VideoResponse resultado =
                service.obtenerVideo("video-01");

        assertEquals("video-01", resultado.id());
        assertEquals("Tecnicas de chocolate", resultado.titulo());

        verify(repository).findById("video-01");
        verifyNoMoreInteractions(repository);
    }

    // PU-SER-VID-10
    @Test
    void videoInexistente() {

        when(repository.findById("inexistente"))
                .thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> service.obtenerVideo("inexistente")
        );

        assertEquals(404, error.getStatusCode().value());
        assertEquals("Video no encontrado", error.getReason());
    }

    // PU-SER-VID-11
    @Test
    void listadoVacio() {

        when(repository.findAllByOrderByTituloAsc())
                .thenReturn(List.of());

        assertTrue(service.listarVideos(
                new FiltroContenidoRequest(null, null, null)
        ).isEmpty());
    }

    // PU-SER-VID-12
    @Test
    void convertirDtoCompleto() {

        when(repository.findById("video-01"))
                .thenReturn(Optional.of(video));

        assertEquals(
                new VideoResponse(
                        "video-01",
                        "Tecnicas de chocolate",
                        new CategoriaResponse(
                                1L, "Chocolateria", "chocolateria"
                        ),
                        nivel,
                        "abcdefghijk",
                        "tecnicas chocolate"
                ),
                service.obtenerVideo("video-01")
        );
    }

    // PU-SER-VID-13
    @Test
    void normalizarFiltros() {

        when(repository
                .findByCategoria_CodigoAndTituloContainingIgnoreCaseOrderByTituloAsc(
                        "chocolateria", "chocolate"
                )).thenReturn(List.of(video));

        comprobarListado(service.listarVideos(
                new FiltroContenidoRequest(
                        " CHOCOLATERIA ", " chocolate ", null
                )
        ));

        verify(repository)
                .findByCategoria_CodigoAndTituloContainingIgnoreCaseOrderByTituloAsc(
                        "chocolateria", "chocolate"
                );

        verifyNoMoreInteractions(repository);
    }

    // PU-SER-VID-14
    @Test
    void ignorarFiltrosEnBlanco() {

        when(repository.findAllByOrderByTituloAsc())
                .thenReturn(List.of(video));

        comprobarListado(service.listarVideos(
                new FiltroContenidoRequest("   ", "   ", null)
        ));

        verify(repository).findAllByOrderByTituloAsc();
        verifyNoMoreInteractions(repository);
    }
}
