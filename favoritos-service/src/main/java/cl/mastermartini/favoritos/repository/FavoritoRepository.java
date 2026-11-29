package cl.mastermartini.favoritos.repository;
import cl.mastermartini.favoritos.model.*; import java.util.*; import org.springframework.data.jpa.repository.JpaRepository;
public interface FavoritoRepository extends JpaRepository<Favorito,Long>{List<Favorito> findByUsuarioIdOrderByFechaAgregadoDesc(Long usuarioId); Optional<Favorito> findByIdAndUsuarioId(Long id,Long usuarioId); boolean existsByUsuarioIdAndTipoAndContenidoId(Long usuarioId,TipoContenido tipo,String contenidoId);}
