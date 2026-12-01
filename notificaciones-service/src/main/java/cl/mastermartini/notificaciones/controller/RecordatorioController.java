package cl.mastermartini.notificaciones.controller;
import cl.mastermartini.notificaciones.model.*; import cl.mastermartini.notificaciones.dto.*; import cl.mastermartini.notificaciones.service.*; import java.util.*; import jakarta.validation.Valid; import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*; import org.springframework.http.HttpStatus;
@RestController @RequestMapping("/api/notificaciones") public class RecordatorioController {
 private final RecordatorioService service; public RecordatorioController(RecordatorioService s){service=s;}
 @GetMapping public List<Recordatorio> listar(Authentication a){return service.listar(Long.valueOf(a.getName()));}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public Recordatorio crear(Authentication a,@Valid @RequestBody RecordatorioRequest e){return service.crear(Long.valueOf(a.getName()),e);}
 @PutMapping("/{id}") public Recordatorio actualizar(Authentication a,@PathVariable Long id,@Valid @RequestBody RecordatorioRequest e){return service.actualizar(Long.valueOf(a.getName()),id,e);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void eliminar(Authentication a,@PathVariable Long id){service.eliminar(Long.valueOf(a.getName()),id);}
}
