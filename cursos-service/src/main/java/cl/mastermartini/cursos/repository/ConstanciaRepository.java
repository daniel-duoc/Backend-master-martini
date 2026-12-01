
package cl.mastermartini.cursos.repository;

import cl.mastermartini.cursos.model.Constancia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ConstanciaRepository
        extends JpaRepository<Constancia, String> {

    Optional<Constancia> findByUsuarioIdAndCursoId(
            Long usuarioId,
            String cursoId
    );

    List<Constancia> findByUsuarioId(
            Long usuarioId
    );
}
