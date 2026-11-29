package cl.mastermartini.recetas.repository;

import cl.mastermartini.recetas.model.Video;
import cl.mastermartini.recetas.model.NivelDificultad;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
        "catalogo.carga-inicial=true",
        "spring.datasource.url=jdbc:h2:mem:repositorios_test",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@Transactional(readOnly = true)
class VideoRepositoryTest {

    @Autowired
    private VideoRepository repository;

    private void comprobarResultados(
            List<Video> resultados,
            Predicate<Video> filtro
    ) {

        List<String> esperados = repository.findAll()
                .stream()
                .filter(filtro)
                .map(Video::getId)
                .sorted()
                .toList();

        List<String> obtenidos = resultados.stream()
                .map(Video::getId)
                .sorted()
                .toList();

        assertEquals(esperados, obtenidos);

        List<String> titulos = resultados.stream()
                .map(Video::getTitulo)
                .toList();

        assertEquals(
                titulos.stream().sorted().toList(),
                titulos
        );
    }

    private boolean contieneTitulo(
            Video video,
            String texto
    ) {

        return video.getTitulo()
                .toLowerCase(Locale.ROOT)
                .contains(texto.toLowerCase(Locale.ROOT));
    }

    private Video obtenerReferencia() {

        return repository.findAllByOrderByTituloAsc().get(0);
    }

    // PI-REP-VID-01
    @Test
    void contarVideos() {

        assertEquals(16L, repository.count());
    }

    // PI-REP-VID-02: Sin filtros
    @Test
    void listarTodosOrdenados() {

        List<Video> resultados =
                repository.findAllByOrderByTituloAsc();

        assertEquals(16, resultados.size());

        comprobarResultados(resultados, v -> true);
    }

    // PI-REP-VID-03: Solo categoria
    @Test
    void filtrarPorCategoria() {

        List<Video> resultados = repository
                .findByCategoria_CodigoOrderByTituloAsc(
                        "chocolateria"
                );

        assertEquals(2, resultados.size());

        comprobarResultados(
                resultados,
                v -> v.getCategoria().getCodigo()
                        .equals("chocolateria")
        );
    }

    // PI-REP-VID-04: Solo titulo
    @Test
    void filtrarPorTitulo() {

        String titulo = obtenerReferencia().getTitulo();

        List<Video> resultados = repository
                .findByTituloContainingIgnoreCaseOrderByTituloAsc(
                        titulo
                );

        assertFalse(resultados.isEmpty());

        comprobarResultados(
                resultados,
                v -> contieneTitulo(v, titulo)
        );
    }

    // PI-REP-VID-05: Solo dificultad
    @Test
    void filtrarPorNivel() {

        for (NivelDificultad nivel : NivelDificultad.values()) {

            comprobarResultados(
                    repository.findByNivelOrderByTituloAsc(nivel),
                    v -> v.getNivel() == nivel
            );
        }
    }

    // PI-REP-VID-06: Categoria y titulo
    @Test
    void filtrarPorCategoriaYTitulo() {

        Video referencia = obtenerReferencia();

        String categoria = referencia.getCategoria().getCodigo();
        String titulo = referencia.getTitulo();

        List<Video> resultados = repository
                .findByCategoria_CodigoAndTituloContainingIgnoreCaseOrderByTituloAsc(
                        categoria,
                        titulo
                );

        assertFalse(resultados.isEmpty());

        comprobarResultados(
                resultados,
                v -> v.getCategoria().getCodigo().equals(categoria)
                        && contieneTitulo(v, titulo)
        );
    }

    // PI-REP-VID-07: Categoria y dificultad
    @Test
    void filtrarPorCategoriaYNivel() {

        Video referencia = obtenerReferencia();

        String categoria = referencia.getCategoria().getCodigo();
        NivelDificultad nivel = referencia.getNivel();

        List<Video> resultados = repository
                .findByCategoria_CodigoAndNivelOrderByTituloAsc(
                        categoria,
                        nivel
                );

        assertFalse(resultados.isEmpty());

        comprobarResultados(
                resultados,
                v -> v.getCategoria().getCodigo().equals(categoria)
                        && v.getNivel() == nivel
        );
    }

    // PI-REP-VID-08: Titulo y dificultad
    @Test
    void filtrarPorTituloYNivel() {

        Video referencia = obtenerReferencia();

        String titulo = referencia.getTitulo();
        NivelDificultad nivel = referencia.getNivel();

        List<Video> resultados = repository
                .findByTituloContainingIgnoreCaseAndNivelOrderByTituloAsc(
                        titulo,
                        nivel
                );

        assertFalse(resultados.isEmpty());

        comprobarResultados(
                resultados,
                v -> contieneTitulo(v, titulo)
                        && v.getNivel() == nivel
        );
    }

    // PI-REP-VID-09: Todos los filtros
    @Test
    void combinarTodosLosFiltros() {

        Video referencia = obtenerReferencia();

        String categoria = referencia.getCategoria().getCodigo();
        String titulo = referencia.getTitulo();
        NivelDificultad nivel = referencia.getNivel();

        List<Video> resultados = repository
                .findByCategoria_CodigoAndTituloContainingIgnoreCaseAndNivelOrderByTituloAsc(
                        categoria,
                        titulo,
                        nivel
                );

        assertFalse(resultados.isEmpty());

        comprobarResultados(
                resultados,
                v -> v.getCategoria().getCodigo().equals(categoria)
                        && contieneTitulo(v, titulo)
                        && v.getNivel() == nivel
        );
    }

    // PI-REP-VID-10
    @Test
    void buscarIgnorandoMayusculas() {

        String titulo = obtenerReferencia().getTitulo();

        List<Video> minusculas = repository
                .findByTituloContainingIgnoreCaseOrderByTituloAsc(
                        titulo.toLowerCase(Locale.ROOT)
                );

        List<Video> mayusculas = repository
                .findByTituloContainingIgnoreCaseOrderByTituloAsc(
                        titulo.toUpperCase(Locale.ROOT)
                );

        assertFalse(minusculas.isEmpty());

        assertEquals(
                minusculas.stream().map(Video::getId).toList(),
                mayusculas.stream().map(Video::getId).toList()
        );
    }

    // PI-REP-VID-11
    @Test
    void buscarTituloInexistente() {

        assertTrue(
                repository
                        .findByTituloContainingIgnoreCaseOrderByTituloAsc(
                                "zzzinexistentezzz"
                        )
                        .isEmpty()
        );
    }

    // PI-REP-VID-12
    @Test
    void buscarCategoriaInexistente() {

        assertTrue(
                repository
                        .findByCategoria_CodigoOrderByTituloAsc(
                                "inexistente"
                        )
                        .isEmpty()
        );
    }

    // PI-REP-VID-13
    @Test
    void buscarVideoPorId() {

        Video referencia = obtenerReferencia();

        Video encontrado = repository
                .findById(referencia.getId())
                .orElseThrow();

        assertEquals(
                referencia.getTitulo(),
                encontrado.getTitulo()
        );
    }

    // PI-REP-VID-14
    @Test
    void buscarIdInexistente() {

        assertTrue(
                repository.findById("video-inexistente").isEmpty()
        );
    }

    // PI-REP-VID-15
    @Test
    void comprobarVideosPorCategoria() {

        List<String> categorias = List.of(
                "chocolateria",
                "pasteleria",
                "heladeria",
                "bolleria",
                "masas-de-hoja",
                "galletas",
                "empanadas",
                "horneo"
        );

        for (String categoria : categorias) {

            assertEquals(
                    2,
                    repository
                            .findByCategoria_CodigoOrderByTituloAsc(
                                    categoria
                            )
                            .size(),
                    "Cantidad incorrecta en: " + categoria
            );
        }
    }

    // PI-REP-VID-16
    @Test
    void comprobarRelacionesYDatos() {

        for (Video video : repository.findAll()) {

            assertNotNull(video.getCategoria());

            assertNotNull(video.getNivel());

            assertNotNull(video.getYoutubeId());

            assertTrue(
                    video.getYoutubeId()
                            .matches("^[A-Za-z0-9_-]{11}$")
            );
        }
    }
}