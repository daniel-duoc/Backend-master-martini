package cl.mastermartini.favoritos.service;
import cl.mastermartini.favoritos.model.*; import cl.mastermartini.favoritos.repository.*; import cl.mastermartini.favoritos.client.*; import org.junit.jupiter.api.Test; import static org.junit.jupiter.api.Assertions.*; import static org.mockito.Mockito.*; import java.util.*;
class FavoritoServiceTest { private final FavoritoRepository repo=mock(FavoritoRepository.class); private final CatalogoClient cliente=mock(CatalogoClient.class); private final FavoritoService s=new FavoritoService(repo,cliente);
 @Test void duplicado(){when(repo.existsByUsuarioIdAndTipoAndContenidoId(1L,TipoContenido.CURSO,"curso-horneo")).thenReturn(true);assertThrows(org.springframework.web.server.ResponseStatusException.class,()->s.agregar(1L,TipoContenido.CURSO,"curso-horneo","Bearer prueba"));verifyNoInteractions(cliente);}
 @Test void noEliminarAjeno(){when(repo.findByIdAndUsuarioId(2L,1L)).thenReturn(Optional.empty());assertThrows(org.springframework.web.server.ResponseStatusException.class,()->s.eliminar(1L,2L));verify(repo,never()).delete(any());}
 @Test void listaPropia(){s.listar(1L);verify(repo).findByUsuarioIdOrderByFechaAgregadoDesc(1L);}
}
