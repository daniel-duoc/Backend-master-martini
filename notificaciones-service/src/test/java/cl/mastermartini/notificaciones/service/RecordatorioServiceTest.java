package cl.mastermartini.notificaciones.service;
import cl.mastermartini.notificaciones.repository.*; import cl.mastermartini.notificaciones.dto.*; import java.time.Instant; import java.util.Optional; import org.junit.jupiter.api.Test; import static org.junit.jupiter.api.Assertions.*; import static org.mockito.Mockito.*;
class RecordatorioServiceTest {private final RecordatorioRepository repo=mock(RecordatorioRepository.class);private final RecordatorioService s=new RecordatorioService(repo);
 @Test void fechaPasada(){assertThrows(org.springframework.web.server.ResponseStatusException.class,()->s.crear(1L,new RecordatorioRequest("Titulo","Mensaje",Instant.EPOCH,true)));verifyNoInteractions(repo);}
 @Test void noEliminarAjeno(){when(repo.findByIdAndUsuarioId(2L,1L)).thenReturn(Optional.empty());assertThrows(org.springframework.web.server.ResponseStatusException.class,()->s.eliminar(1L,2L));verify(repo,never()).delete(any());}
 @Test void listaPropia(){s.listar(1L);verify(repo).findByUsuarioIdOrderByProgramadoParaAsc(1L);}
}
