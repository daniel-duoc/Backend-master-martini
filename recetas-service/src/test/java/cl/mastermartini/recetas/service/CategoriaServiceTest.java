package cl.mastermartini.recetas.service;

import cl.mastermartini.recetas.dto.CategoriaResponse;
import cl.mastermartini.recetas.model.Categoria;
import cl.mastermartini.recetas.repository.CategoriaRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CategoriaServiceTest {

    private CategoriaRepository repository;
    private CategoriaService service;

    @BeforeEach
    void configurar() {
        repository = mock(CategoriaRepository.class);
        service = new CategoriaService(repository);
    }

    private Categoria crearCategoria(
            Long id,
            String nombre,
            String codigo
    ) {
        Categoria categoria = mock(Categoria.class);

        when(categoria.getId()).thenReturn(id);
        when(categoria.getNombre()).thenReturn(nombre);
        when(categoria.getCodigo()).thenReturn(codigo);

        return categoria;
    }

    private List<CategoriaResponse> listarUnaCategoria() {

        Categoria categoria = crearCategoria(
                1L, "Chocolateria", "chocolateria"
        );

        when(repository.findAllByOrderByNombreAsc())
                .thenReturn(List.of(categoria));

        return service.listarCategorias();
    }

    // PU-SER-CAT-01
    @Test
    void listarCategorias() {

        assertEquals(1, listarUnaCategoria().size());
    }

    // PU-SER-CAT-02
    @Test
    void listadoVacio() {

        when(repository.findAllByOrderByNombreAsc())
                .thenReturn(List.of());

        assertTrue(service.listarCategorias().isEmpty());
    }

    // PU-SER-CAT-03
    @Test
    void convertirId() {

        assertEquals(
                1L,
                listarUnaCategoria().get(0).id()
        );
    }

    // PU-SER-CAT-04
    @Test
    void convertirNombre() {

        assertEquals(
                "Chocolateria",
                listarUnaCategoria().get(0).nombre()
        );
    }

    // PU-SER-CAT-05
    @Test
    void convertirCodigo() {

        assertEquals(
                "chocolateria",
                listarUnaCategoria().get(0).codigo()
        );
    }

    // PU-SER-CAT-06
    @Test
    void mantenerOrdenRepositorio() {

        Categoria primera = crearCategoria(
                1L, "Chocolateria", "chocolateria"
        );

        Categoria segunda = crearCategoria(
                2L, "Pasteleria", "pasteleria"
        );

        when(repository.findAllByOrderByNombreAsc())
                .thenReturn(List.of(primera, segunda));

        List<CategoriaResponse> resultado =
                service.listarCategorias();

        assertEquals("Chocolateria", resultado.get(0).nombre());
        assertEquals("Pasteleria", resultado.get(1).nombre());
    }

    // PU-SER-CAT-07
    @Test
    void convertirMultiplesCategorias() {

        Categoria primera = crearCategoria(
                1L, "Chocolateria", "chocolateria"
        );

        Categoria segunda = crearCategoria(
                2L, "Pasteleria", "pasteleria"
        );

        when(repository.findAllByOrderByNombreAsc())
                .thenReturn(List.of(primera, segunda));

        assertEquals(
                List.of(
                        new CategoriaResponse(
                                1L, "Chocolateria", "chocolateria"
                        ),
                        new CategoriaResponse(
                                2L, "Pasteleria", "pasteleria"
                        )
                ),
                service.listarCategorias()
        );
    }

    // PU-SER-CAT-08
    @Test
    void verificarLlamadaRepositorio() {

        when(repository.findAllByOrderByNombreAsc())
                .thenReturn(List.of());

        service.listarCategorias();

        verify(repository, times(1))
                .findAllByOrderByNombreAsc();

        verifyNoMoreInteractions(repository);
    }
}