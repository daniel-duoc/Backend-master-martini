package cl.mastermartini.recetas.repository;

import cl.mastermartini.recetas.model.Categoria;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
        "catalogo.carga-inicial=true",
        "spring.datasource.url=jdbc:h2:mem:repositorios_test",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@Transactional(readOnly = true)
class CategoriaRepositoryTest {

    @Autowired
    private CategoriaRepository repository;

    // PI-REP-CAT-01
    @Test
    void contarCategorias() {

        assertEquals(8L, repository.count());
    }

    // PI-REP-CAT-02
    @Test
    void buscarCategoriaExistente() {

        Categoria categoria = repository
                .findByCodigo("chocolateria")
                .orElseThrow();

        assertEquals("chocolateria", categoria.getCodigo());
        assertEquals("Chocolatería", categoria.getNombre());
    }

    // PI-REP-CAT-03
    @Test
    void buscarCategoriaInexistente() {

        assertTrue(
                repository.findByCodigo("inexistente").isEmpty()
        );
    }

    // PI-REP-CAT-04
    @Test
    void comprobarExistenciaCategoria() {

        assertTrue(repository.existsByCodigo("galletas"));
    }

    // PI-REP-CAT-05
    @Test
    void comprobarCategoriaInexistente() {

        assertFalse(repository.existsByCodigo("inexistente"));
    }

    // PI-REP-CAT-06
    @Test
    void listarCategoriasOrdenadas() {

        List<String> nombres = repository
                .findAllByOrderByNombreAsc()
                .stream()
                .map(Categoria::getNombre)
                .toList();

        assertEquals(8, nombres.size());

        assertEquals(
                nombres.stream().sorted().toList(),
                nombres
        );
    }

    // PI-REP-CAT-07
    @Test
    void comprobarCodigosUnicos() {

        long total = repository.findAll()
                .stream()
                .map(Categoria::getCodigo)
                .distinct()
                .count();

        assertEquals(8L, total);
    }

    // PI-REP-CAT-08
    @Test
    void comprobarCategoriasOriginales() {

        List<String> esperadas = List.of(
                "chocolateria",
                "pasteleria",
                "heladeria",
                "bolleria",
                "masas-de-hoja",
                "galletas",
                "empanadas",
                "horneo"
        );

        for (String codigo : esperadas) {

            assertTrue(
                    repository.existsByCodigo(codigo),
                    "Categoria faltante: " + codigo
            );
        }
    }
}
