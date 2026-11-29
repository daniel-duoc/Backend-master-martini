package cl.mastermartini.notificaciones.service;
import cl.mastermartini.notificaciones.model.*; import cl.mastermartini.notificaciones.dto.*; import cl.mastermartini.notificaciones.repository.*; import java.util.*; import java.time.Instant; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import org.springframework.web.server.ResponseStatusException; import org.springframework.http.HttpStatus;
@Service public class RecordatorioService {
 private final RecordatorioRepository repo; public RecordatorioService(RecordatorioRepository r){repo=r;}
 public List<Recordatorio> listar(Long u){return repo.findByUsuarioIdOrderByProgramadoParaAsc(u);}
 private Recordatorio buscar(Long u,Long id){return repo.findByIdAndUsuarioId(id,u).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Recordatorio no encontrado"));}
 private void validar(RecordatorioRequest e){if(e.activo()&&!e.programadoPara().isAfter(Instant.now()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Fecha debe ser futura");}
 public Recordatorio crear(Long u,RecordatorioRequest e){validar(e);return repo.save(new Recordatorio(u,e.titulo().trim(),e.mensaje().trim(),e.programadoPara(),e.activo()));}
 @Transactional public Recordatorio actualizar(Long u,Long id,RecordatorioRequest e){var r=buscar(u,id);validar(e);r.actualizar(e.titulo().trim(),e.mensaje().trim(),e.programadoPara(),e.activo());return r;}
 @Transactional public void eliminar(Long u,Long id){repo.delete(buscar(u,id));}
}
