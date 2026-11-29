package cl.mastermartini.recetas.repository;

import cl.mastermartini.recetas.model.Receta;
import cl.mastermartini.recetas.model.NivelDificultad;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RecetaRepository
        extends JpaRepository<Receta, String> {

    // Listar todas las recetas
    List<Receta> findAllByOrderByTituloAsc();

    // Buscar por categoria
    List<Receta> findByCategoria_CodigoOrderByTituloAsc(
            String codigo
    );

    // Buscar por titulo
    List<Receta> findByTituloContainingIgnoreCaseOrderByTituloAsc(
            String titulo
    );

    // Buscar por nivel de dificultad
    List<Receta> findByNivelOrderByTituloAsc(
            NivelDificultad nivel
    );

    // Buscar por categoria y titulo
    List<Receta> findByCategoria_CodigoAndTituloContainingIgnoreCaseOrderByTituloAsc(
            String codigo,
            String titulo
    );

    // Buscar por categoria y dificultad
    List<Receta> findByCategoria_CodigoAndNivelOrderByTituloAsc(
            String codigo,
            NivelDificultad nivel
    );

    // Buscar por titulo y dificultad
    List<Receta> findByTituloContainingIgnoreCaseAndNivelOrderByTituloAsc(
            String titulo,
            NivelDificultad nivel
    );

    // Combinar todos los filtros
    List<Receta> findByCategoria_CodigoAndTituloContainingIgnoreCaseAndNivelOrderByTituloAsc(
            String codigo,
            String titulo,
            NivelDificultad nivel
    );
}