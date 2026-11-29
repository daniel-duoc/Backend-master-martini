package cl.mastermartini.notificaciones.repository;
import cl.mastermartini.notificaciones.model.Recordatorio; import java.util.*; import org.springframework.data.jpa.repository.JpaRepository;
public interface RecordatorioRepository extends JpaRepository<Recordatorio,Long>{List<Recordatorio> findByUsuarioIdOrderByProgramadoParaAsc(Long usuarioId);Optional<Recordatorio> findByIdAndUsuarioId(Long id,Long usuarioId);}
