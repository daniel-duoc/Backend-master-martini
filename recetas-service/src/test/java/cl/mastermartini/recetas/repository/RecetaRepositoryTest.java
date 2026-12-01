package cl.mastermartini.recetas.repository;

import cl.mastermartini.recetas.model.Receta;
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
class RecetaRepositoryTest {

    @Autowired
    private RecetaRepository repository;

    private void comprobarResultados(
            List<Receta> resultados,
            Predicate<Receta> filtro
    ) {

        List<String> esperados = repository.findAll()
                .stream()
                .filter(filtro)
                .map(Receta::getId)
                .sorted()
                .toList();

        List<String> obtenidos = resultados.stream()
                .map(Receta::getId)
                .sorted()
                .toList();

        assertEquals(esperados, obtenidos);

        List<String> titulos = resultados.stream()
                .map(Receta::getTitulo)
                .toList();

        assertEquals(
                titulos.stream().sorted().toList(),
                titulos
        );
    }

    private boolean contieneTitulo(
            Receta receta,
            String texto
    ) {

        return receta.getTitulo()
                .toLowerCase(Locale.ROOT)
                .contains(texto.toLowerCase(Locale.ROOT));
    }

    // PI-REP-REC-01
    @Test
    void contarRecetas() {

        assertEquals(24L, repository.count());
    }

    // PI-REP-REC-02: Sin filtros
    @Test
    void listarTodasOrdenadas() {

        List<Receta> resultados =
                repository.findAllByOrderByTituloAsc();

        assertEquals(24, resultados.size());

        comprobarResultados(resultados, r -> true);
    }

    // PI-REP-REC-03: Solo categoria
    @Test
    void filtrarPorCategoria() {

        List<Receta> resultados = repository
                .findByCategoria_CodigoOrderByTituloAsc(
                        "chocolateria"
                );

        assertEquals(3, resultados.size());

        comprobarResultados(
                resultados,
                r -> r.getCategoria().getCodigo()
                        .equals("chocolateria")
        );
    }

    // PI-REP-REC-04: Solo titulo
    @Test
    void filtrarPorTitulo() {

        List<Receta> resultados = repository
                .findByTituloContainingIgnoreCaseOrderByTituloAsc(
                        "chocolate"
                );

        assertFalse(resultados.isEmpty());

        comprobarResultados(
                resultados,
                r -> contieneTitulo(r, "chocolate")
        );
    }

    // PI-REP-REC-05: Solo dificultad
    @Test
    void filtrarPorNivel() {

        for (NivelDificultad nivel : NivelDificultad.values()) {

            comprobarResultados(
                    repository.findByNivelOrderByTituloAsc(nivel),
                    r -> r.getNivel() == nivel
            );
        }
    }

    // PI-REP-REC-06: Categoria y titulo
    @Test
    void filtrarPorCategoriaYTitulo() {

        List<Receta> resultados = repository
                .findByCategoria_CodigoAndTituloContainingIgnoreCaseOrderByTituloAsc(
                        "chocolateria",
                        "chocolate"
                );

        assertFalse(resultados.isEmpty());

        comprobarResultados(
                resultados,
                r -> r.getCategoria().getCodigo()
                        .equals("chocolateria")
                        && contieneTitulo(r, "chocolate")
        );
    }

    // PI-REP-REC-07: Categoria y dificultad
    @Test
    void filtrarPorCategoriaYNivel() {

        Receta referencia = repository
                .findAllByOrderByTituloAsc()
                .get(0);

        String categoria = referencia.getCategoria().getCodigo();

        NivelDificultad nivel = referencia.getNivel();

        List<Receta> resultados = repository
                .findByCategoria_CodigoAndNivelOrderByTituloAsc(
                        categoria,
                        nivel
                );

        assertFalse(resultados.isEmpty());

        comprobarResultados(
                resultados,
                r -> r.getCategoria().getCodigo().equals(categoria)
                        && r.getNivel() == nivel
        );
    }

    // PI-REP-REC-08: Titulo y dificultad
    @Test
    void filtrarPorTituloYNivel() {

        Receta referencia = repository
                .findAllByOrderByTituloAsc()
                .get(0);

        String titulo = referencia.getTitulo();

        NivelDificultad nivel = referencia.getNivel();

        List<Receta> resultados = repository
                .findByTituloContainingIgnoreCaseAndNivelOrderByTituloAsc(
                        titulo,
                        nivel
                );

        assertFalse(resultados.isEmpty());

        comprobarResultados(
                resultados,
                r -> contieneTitulo(r, titulo)
                        && r.getNivel() == nivel
        );
    }

    // PI-REP-REC-09: Todos los filtros
    @Test
    void combinarTodosLosFiltros() {

        Receta referencia = repository
                .findAllByOrderByTituloAsc()
                .get(0);

        String categoria = referencia.getCategoria().getCodigo();
        String titulo = referencia.getTitulo();
        NivelDificultad nivel = referencia.getNivel();

        List<Receta> resultados = repository
                .findByCategoria_CodigoAndTituloContainingIgnoreCaseAndNivelOrderByTituloAsc(
                        categoria,
                        titulo,
                        nivel
                );

        assertFalse(resultados.isEmpty());

        comprobarResultados(
                resultados,
                r -> r.getCategoria().getCodigo().equals(categoria)
                        && contieneTitulo(r, titulo)
                        && r.getNivel() == nivel
        );
    }

    // PI-REP-REC-10
    @Test
    void buscarIgnorandoMayusculas() {

        List<Receta> minusculas = repository
                .findByTituloContainingIgnoreCaseOrderByTituloAsc(
                        "chocolate"
                );

        List<Receta> mayusculas = repository
                .findByTituloContainingIgnoreCaseOrderByTituloAsc(
                        "CHOCOLATE"
                );

        assertFalse(minusculas.isEmpty());

        assertEquals(
                minusculas.stream().map(Receta::getId).toList(),
                mayusculas.stream().map(Receta::getId).toList()
        );
    }

    // PI-REP-REC-11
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

    // PI-REP-REC-12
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

    // PI-REP-REC-13
    @Test
    void buscarRecetaPorId() {

        Receta referencia = repository
                .findAllByOrderByTituloAsc()
                .get(0);

        Receta encontrada = repository
                .findById(referencia.getId())
                .orElseThrow();

        assertEquals(
                referencia.getTitulo(),
                encontrada.getTitulo()
        );
    }

    // PI-REP-REC-14
    @Test
    void buscarIdInexistente() {

        assertTrue(
                repository.findById("receta-inexistente").isEmpty()
        );
    }

    // PI-REP-REC-15
    @Test
    void comprobarRecetasPorCategoria() {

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
                    3,
                    repository
                            .findByCategoria_CodigoOrderByTituloAsc(
                                    categoria
                            )
                            .size(),
                    "Cantidad incorrecta en: " + categoria
            );
        }
    }

    // PI-REP-REC-16
    @Test
    void comprobarRelaciones() {

        for (Receta receta : repository.findAll()) {

            assertNotNull(receta.getCategoria());

            assertNotNull(receta.getNivel());

            assertFalse(receta.getIngredientes().isEmpty());

            assertFalse(receta.getPasos().isEmpty());
        }
    }
}
