package cl.mastermartini.recetas.repository;

import cl.mastermartini.recetas.model.Video;
import cl.mastermartini.recetas.model.NivelDificultad;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VideoRepository
        extends JpaRepository<Video, String> {

    // Listar todos los videos
    List<Video> findAllByOrderByTituloAsc();

    // Buscar por categoria
    List<Video> findByCategoria_CodigoOrderByTituloAsc(
            String codigo
    );

    // Buscar por titulo
    List<Video> findByTituloContainingIgnoreCaseOrderByTituloAsc(
            String titulo
    );

    // Buscar por nivel de dificultad
    List<Video> findByNivelOrderByTituloAsc(
            NivelDificultad nivel
    );

    // Buscar por categoria y titulo
    List<Video> findByCategoria_CodigoAndTituloContainingIgnoreCaseOrderByTituloAsc(
            String codigo,
            String titulo
    );

    // Buscar por categoria y dificultad
    List<Video> findByCategoria_CodigoAndNivelOrderByTituloAsc(
            String codigo,
            NivelDificultad nivel
    );

    // Buscar por titulo y dificultad
    List<Video> findByTituloContainingIgnoreCaseAndNivelOrderByTituloAsc(
            String titulo,
            NivelDificultad nivel
    );

    // Combinar todos los filtros
    List<Video> findByCategoria_CodigoAndTituloContainingIgnoreCaseAndNivelOrderByTituloAsc(
            String codigo,
            String titulo,
            NivelDificultad nivel
    );
}