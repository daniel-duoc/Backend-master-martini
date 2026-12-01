package cl.mastermartini.recetas.repository;

import cl.mastermartini.recetas.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoriaRepository
        extends JpaRepository<Categoria, Long> {

    Optional<Categoria> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);

    List<Categoria> findAllByOrderByNombreAsc();
}