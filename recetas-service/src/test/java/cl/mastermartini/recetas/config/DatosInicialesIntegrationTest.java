package cl.mastermartini.recetas.config;

import cl.mastermartini.recetas.model.Receta;
import cl.mastermartini.recetas.repository.CategoriaRepository;
import cl.mastermartini.recetas.repository.RecetaRepository;
import cl.mastermartini.recetas.repository.VideoRepository;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
        "catalogo.carga-inicial=true",
        "spring.datasource.url=jdbc:h2:mem:catalogo_test",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class DatosInicialesIntegrationTest {

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private RecetaRepository recetaRepository;

    @Autowired
    private VideoRepository videoRepository;

    @Autowired
    private DatosInicialesConfig inicializador;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // PI-CAT-01: Verificar cantidad de categorias
    @Test
    void verificarCategorias() {

        assertEquals(8L, categoriaRepository.count());
    }

    // PI-CAT-02: Verificar cantidad de recetas
    @Test
    void verificarRecetas() {

        assertEquals(24L, recetaRepository.count());
    }

    // PI-CAT-03: Verificar cantidad de videos
    @Test
    void verificarVideos() {

        assertEquals(16L, videoRepository.count());
    }

    // PI-CAT-04: Verificar cantidad de ingredientes
    @Test
    @Transactional(readOnly = true)
    void verificarIngredientes() {

        long total = recetaRepository.findAll()
                .stream()
                .mapToLong(r -> r.getIngredientes().size())
                .sum();

        assertEquals(149L, total);
    }

    // PI-CAT-05: Verificar cantidad de pasos
    @Test
    @Transactional(readOnly = true)
    void verificarPasosPreparacion() {

        long total = recetaRepository.findAll()
                .stream()
                .mapToLong(r -> r.getPasos().size())
                .sum();

        assertEquals(147L, total);
    }

    // PI-CAT-06: Verificar total de contenidos
    @Test
    void verificarTotalContenidos() {

        long total = recetaRepository.count()
                + videoRepository.count();

        assertEquals(40L, total);
    }

    // PI-CAT-07: Todas las recetas tienen categoria
    @Test
    @Transactional(readOnly = true)
    void verificarCategoriasDeRecetas() {

        for (Receta receta : recetaRepository.findAll()) {

            assertNotNull(receta.getCategoria());
        }
    }

    // PI-CAT-08: Todos los videos tienen categoria
    @Test
    @Transactional(readOnly = true)
    void verificarCategoriasDeVideos() {

        videoRepository.findAll().forEach(video ->
                assertNotNull(video.getCategoria())
        );
    }

    // PI-CAT-09: Todas las recetas tienen ingredientes
    @Test
    @Transactional(readOnly = true)
    void verificarRecetasConIngredientes() {

        for (Receta receta : recetaRepository.findAll()) {

            assertFalse(receta.getIngredientes().isEmpty());
        }
    }

    // PI-CAT-10: Todas las recetas tienen pasos
    @Test
    @Transactional(readOnly = true)
    void verificarRecetasConPasos() {

        for (Receta receta : recetaRepository.findAll()) {

            assertFalse(receta.getPasos().isEmpty());
        }
    }

    // PI-CAT-11: Verificar identificadores de YouTube
    @Test
    void verificarIdentificadoresYoutube() {

        videoRepository.findAll().forEach(video -> {

            assertNotNull(video.getYoutubeId());

            assertTrue(
                    video.getYoutubeId()
                            .matches("^[A-Za-z0-9_-]{11}$")
            );
        });
    }

    // PI-CAT-12: Verificar identificadores de recetas
    @Test
    void verificarIdentificadoresRecetas() {

        long identificadoresUnicos =
                recetaRepository.findAll()
                        .stream()
                        .map(Receta::getId)
                        .distinct()
                        .count();

        assertEquals(24L, identificadoresUnicos);
    }

    // PI-CAT-13: Verificar identificadores de videos
    @Test
    void verificarIdentificadoresVideos() {

        long identificadoresUnicos =
                videoRepository.findAll()
                        .stream()
                        .map(video -> video.getId())
                        .distinct()
                        .count();

        assertEquals(16L, identificadoresUnicos);
    }

    // PI-CAT-14: Evitar duplicados al repetir la carga
    @Test
    void verificarIdempotencia() throws Exception {

        inicializador.run(
                new DefaultApplicationArguments()
        );

        inicializador.run(
                new DefaultApplicationArguments()
        );

        assertEquals(8L, categoriaRepository.count());
        assertEquals(24L, recetaRepository.count());
        assertEquals(16L, videoRepository.count());

        verificarRegistrosTotales();
    }

    // PI-CAT-15: Verificar los 344 registros en H2
    @Test
    void verificarRegistrosTotales() {

        Long total = jdbcTemplate.queryForObject(
                """
                SELECT SUM(cantidad)
                FROM (
                    SELECT COUNT(*) AS cantidad FROM categorias
                    UNION ALL
                    SELECT COUNT(*) FROM recetas
                    UNION ALL
                    SELECT COUNT(*) FROM videos
                    UNION ALL
                    SELECT COUNT(*) FROM ingredientes
                    UNION ALL
                    SELECT COUNT(*) FROM pasos_preparacion
                ) registros
                """,
                Long.class
        );

        assertNotNull(total);
        assertEquals(344L, total.longValue());
    }
}
