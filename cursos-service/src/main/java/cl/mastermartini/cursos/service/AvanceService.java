package cl.mastermartini.cursos.service;
import cl.mastermartini.cursos.model.Avance; import cl.mastermartini.cursos.repository.AvanceRepository; import java.util.*; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import org.springframework.web.server.ResponseStatusException; import org.springframework.http.HttpStatus;
@Service public class AvanceService {
 private final AvanceRepository repo; private final Catalogo catalogo; private final org.springframework.transaction.support.TransactionTemplate tx;
 public AvanceService(AvanceRepository r,Catalogo c,org.springframework.transaction.PlatformTransactionManager manager){repo=r;catalogo=c;tx=new org.springframework.transaction.support.TransactionTemplate(manager); }
 @Transactional(readOnly=true) public Set<String> leer(Long u){Set<String> s=new TreeSet<>();repo.findByUsuarioId(u).forEach(a->s.add(a.getLeccion()));return s;}
 public synchronized Set<String> sincronizar(Long u,Set<String> claves){return tx.execute(status->{if(claves.stream().anyMatch(k->k==null||!catalogo.valida(k)))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Leccion desconocida"); Set<String> existentes=leer(u); for(String k:claves)if(!existentes.contains(k))repo.save(new Avance(u,k));return leer(u);});}
}
