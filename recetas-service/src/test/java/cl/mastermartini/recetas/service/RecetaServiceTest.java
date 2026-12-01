package cl.mastermartini.recetas.service;

import cl.mastermartini.recetas.dto.*;
import cl.mastermartini.recetas.model.*;
import cl.mastermartini.recetas.repository.RecetaRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RecetaServiceTest {

    private RecetaRepository repository;
    private RecetaService service;
    private Receta receta;

    private final NivelDificultad nivel =
            NivelDificultad.values()[0];

    @BeforeEach
    void configurar() {

        repository = mock(RecetaRepository.class);
        service = new RecetaService(repository);

        Categoria categoria = mock(Categoria.class);

        when(categoria.getId()).thenReturn(1L);
        when(categoria.getNombre()).thenReturn("Chocolateria");
        when(categoria.getCodigo()).thenReturn("chocolateria");

        receta = mock(Receta.class);

        when(receta.getId()).thenReturn("receta-01");
        when(receta.getTitulo()).thenReturn("Torta de chocolate");
        when(receta.getCategoria()).thenReturn(categoria);
        when(receta.getNivel()).thenReturn(nivel);
        when(receta.getImagenUrl()).thenReturn("https://example.com/torta.jpg");
        when(receta.getConsultaImagen()).thenReturn("torta chocolate");
    }

    private void comprobarListado(
            List<RecetaResumenResponse> resultado
    ) {

        assertEquals(1, resultado.size());
        assertEquals("receta-01", resultado.get(0).id());
        assertEquals("Torta de chocolate", resultado.get(0).titulo());
    }

    private void configurarDetalle() {

        Ingrediente ingrediente1 = mock(Ingrediente.class);
        Ingrediente ingrediente2 = mock(Ingrediente.class);

        when(ingrediente1.getDescripcion())
                .thenReturn("200 g de chocolate");

        when(ingrediente2.getDescripcion())
                .thenReturn("100 g de harina");

        PasoPreparacion paso1 = mock(PasoPreparacion.class);
        PasoPreparacion paso2 = mock(PasoPreparacion.class);

        when(paso1.getDescripcion())
                .thenReturn("Derretir el chocolate");

        when(paso2.getDescripcion())
                .thenReturn("Mezclar los ingredientes");

        when(receta.getIngredientes())
                .thenReturn(List.of(ingrediente1, ingrediente2));

        when(receta.getPasos())
                .thenReturn(List.of(paso1, paso2));

        when(repository.findById("receta-01"))
                .thenReturn(Optional.of(receta));
    }

    // PU-SER-REC-01
    @Test
    void listarSinFiltros() {

        when(repository.findAllByOrderByTituloAsc())
                .thenReturn(List.of(receta));

        comprobarListado(service.listarRecetas(
                new FiltroContenidoRequest(null, null, null)
        ));

        verify(repository).findAllByOrderByTituloAsc();
        verifyNoMoreInteractions(repository);
    }

    // PU-SER-REC-02
    @Test
    void filtrarPorCategoria() {

        when(repository.findByCategoria_CodigoOrderByTituloAsc(
                "chocolateria"
        )).thenReturn(List.of(receta));

        comprobarListado(service.listarRecetas(
                new FiltroContenidoRequest("chocolateria", null, null)
        ));

        verify(repository)
                .findByCategoria_CodigoOrderByTituloAsc("chocolateria");

        verifyNoMoreInteractions(repository);
    }

    // PU-SER-REC-03
    @Test
    void filtrarPorTitulo() {

        when(repository.findByTituloContainingIgnoreCaseOrderByTituloAsc(
                "chocolate"
        )).thenReturn(List.of(receta));

        comprobarListado(service.listarRecetas(
                new FiltroContenidoRequest(null, "chocolate", null)
        ));

        verify(repository)
                .findByTituloContainingIgnoreCaseOrderByTituloAsc("chocolate");

        verifyNoMoreInteractions(repository);
    }

    // PU-SER-REC-04
    @Test
    void filtrarPorNivel() {

        when(repository.findByNivelOrderByTituloAsc(nivel))
                .thenReturn(List.of(receta));

        comprobarListado(service.listarRecetas(
                new FiltroContenidoRequest(null, null, nivel)
        ));

        verify(repository).findByNivelOrderByTituloAsc(nivel);
        verifyNoMoreInteractions(repository);
    }

    // PU-SER-REC-05
    @Test
    void filtrarPorCategoriaYTitulo() {

        when(repository
                .findByCategoria_CodigoAndTituloContainingIgnoreCaseOrderByTituloAsc(
                        "chocolateria", "chocolate"
                )).thenReturn(List.of(receta));

        comprobarListado(service.listarRecetas(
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

    // PU-SER-REC-06
    @Test
    void filtrarPorCategoriaYNivel() {

        when(repository.findByCategoria_CodigoAndNivelOrderByTituloAsc(
                "chocolateria", nivel
        )).thenReturn(List.of(receta));

        comprobarListado(service.listarRecetas(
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

    // PU-SER-REC-07
    @Test
    void filtrarPorTituloYNivel() {

        when(repository
                .findByTituloContainingIgnoreCaseAndNivelOrderByTituloAsc(
                        "chocolate", nivel
                )).thenReturn(List.of(receta));

        comprobarListado(service.listarRecetas(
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

    // PU-SER-REC-08
    @Test
    void aplicarTodosLosFiltros() {

        when(repository
                .findByCategoria_CodigoAndTituloContainingIgnoreCaseAndNivelOrderByTituloAsc(
                        "chocolateria", "chocolate", nivel
                )).thenReturn(List.of(receta));

        comprobarListado(service.listarRecetas(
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

    // PU-SER-REC-09
    @Test
    void obtenerRecetaPorId() {

        configurarDetalle();

        RecetaDetalleResponse resultado =
                service.obtenerReceta("receta-01");

        assertEquals("receta-01", resultado.id());
        assertEquals("Torta de chocolate", resultado.titulo());

        verify(repository).findById("receta-01");
        verifyNoMoreInteractions(repository);
    }

    // PU-SER-REC-10
    @Test
    void recetaInexistente() {

        when(repository.findById("inexistente"))
                .thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> service.obtenerReceta("inexistente")
        );

        assertEquals(404, error.getStatusCode().value());
        assertEquals("Receta no encontrada", error.getReason());
    }

    // PU-SER-REC-11
    @Test
    void listadoVacio() {

        when(repository.findAllByOrderByTituloAsc())
                .thenReturn(List.of());

        assertTrue(service.listarRecetas(
                new FiltroContenidoRequest(null, null, null)
        ).isEmpty());
    }

    // PU-SER-REC-12
    @Test
    void convertirResumenCompleto() {

        when(repository.findAllByOrderByTituloAsc())
                .thenReturn(List.of(receta));

        RecetaResumenResponse resultado = service.listarRecetas(
                new FiltroContenidoRequest(null, null, null)
        ).get(0);

        assertEquals(
                new RecetaResumenResponse(
                        "receta-01",
                        "Torta de chocolate",
                        new CategoriaResponse(
                                1L, "Chocolateria", "chocolateria"
                        ),
                        nivel,
                        "https://example.com/torta.jpg",
                        "torta chocolate"
                ),
                resultado
        );
    }

    // PU-SER-REC-13
    @Test
    void convertirDetalleCompleto() {

        configurarDetalle();

        assertEquals(
                new RecetaDetalleResponse(
                        "receta-01",
                        "Torta de chocolate",
                        new CategoriaResponse(
                                1L, "Chocolateria", "chocolateria"
                        ),
                        nivel,
                        "https://example.com/torta.jpg",
                        "torta chocolate",
                        List.of(
                                "200 g de chocolate",
                                "100 g de harina"
                        ),
                        List.of(
                                "Derretir el chocolate",
                                "Mezclar los ingredientes"
                        )
                ),
                service.obtenerReceta("receta-01")
        );
    }

    // PU-SER-REC-14
    @Test
    void convertirIngredientes() {

        configurarDetalle();

        assertEquals(
                List.of("200 g de chocolate", "100 g de harina"),
                service.obtenerReceta("receta-01").ingredientes()
        );
    }

    // PU-SER-REC-15
    @Test
    void convertirPasosPreparacion() {

        configurarDetalle();

        assertEquals(
                List.of(
                        "Derretir el chocolate",
                        "Mezclar los ingredientes"
                ),
                service.obtenerReceta("receta-01").pasos()
        );
    }

    // PU-SER-REC-16
    @Test
    void normalizarFiltros() {

        when(repository
                .findByCategoria_CodigoAndTituloContainingIgnoreCaseOrderByTituloAsc(
                        "chocolateria", "chocolate"
                )).thenReturn(List.of(receta));

        comprobarListado(service.listarRecetas(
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

    // PU-SER-REC-17
    @Test
    void ignorarFiltrosEnBlanco() {

        when(repository.findAllByOrderByTituloAsc())
                .thenReturn(List.of(receta));

        comprobarListado(service.listarRecetas(
                new FiltroContenidoRequest("   ", "   ", null)
        ));

        verify(repository).findAllByOrderByTituloAsc();
        verifyNoMoreInteractions(repository);
    }

    // PU-SER-REC-18
    @Test
    void convertirDetalleSinIngredientesNiPasos() {

        when(receta.getIngredientes()).thenReturn(List.of());
        when(receta.getPasos()).thenReturn(List.of());

        when(repository.findById("receta-01"))
                .thenReturn(Optional.of(receta));

        RecetaDetalleResponse resultado =
                service.obtenerReceta("receta-01");

        assertTrue(resultado.ingredientes().isEmpty());
        assertTrue(resultado.pasos().isEmpty());
    }
}
