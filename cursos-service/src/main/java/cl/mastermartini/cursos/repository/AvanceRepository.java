package cl.mastermartini.cursos.repository;
import cl.mastermartini.cursos.model.Avance; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface AvanceRepository extends JpaRepository<Avance,String>{List<Avance> findByUsuarioId(Long usuarioId);}
