package cl.mastermartini.favoritos.service;
import cl.mastermartini.favoritos.model.*; import cl.mastermartini.favoritos.repository.*; import cl.mastermartini.favoritos.client.*; import java.util.*; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import org.springframework.dao.DataIntegrityViolationException; import org.springframework.web.server.ResponseStatusException; import org.springframework.http.HttpStatus;
@Service public class FavoritoService {
 private final FavoritoRepository repo; private final CatalogoClient catalogo;
 public FavoritoService(FavoritoRepository r,CatalogoClient c){repo=r;catalogo=c;}
 public List<Favorito> listar(Long u){return repo.findByUsuarioIdOrderByFechaAgregadoDesc(u);}
 public Favorito agregar(Long u,TipoContenido t,String id,String token){if(repo.existsByUsuarioIdAndTipoAndContenidoId(u,t,id))throw new ResponseStatusException(HttpStatus.CONFLICT,"Favorito existente");String titulo=catalogo.titulo(t,id,token);try{return repo.saveAndFlush(new Favorito(u,t,id,titulo));}catch(DataIntegrityViolationException e){throw new ResponseStatusException(HttpStatus.CONFLICT,"Favorito existente",e);}}
 @Transactional public void eliminar(Long u,Long id){repo.delete(repo.findByIdAndUsuarioId(id,u).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Favorito no encontrado")));}
}
