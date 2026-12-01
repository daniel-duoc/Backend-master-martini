package cl.mastermartini.cursos.controller;
import cl.mastermartini.cursos.service.*; import java.util.*; import jakarta.validation.Valid; import jakarta.validation.constraints.*; import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*;
@RestController public class CursosController {
 private final Catalogo catalogo; private final AvanceService avance;
 public CursosController(Catalogo c,AvanceService a){catalogo=c;avance=a;}
 public record Progreso(@NotNull @Size(max=500) Set<@NotBlank @Size(max=255) String> lecciones){}
 @GetMapping("/api/cursos") public List<Catalogo.Curso> listar(){return catalogo.listar();}
 @GetMapping("/api/cursos/{id}") public Catalogo.Curso detalle(@PathVariable String id){return catalogo.obtener(id);}
 @GetMapping("/api/cursos/{id}/lecciones") public List<Catalogo.Leccion> lecciones(@PathVariable String id){return catalogo.obtener(id).lecciones();}
 @GetMapping("/api/cursos/progreso") public Progreso progreso(Authentication a){return new Progreso(avance.leer(Long.valueOf(a.getName())));}
 @PostMapping({"/api/cursos/progreso","/api/me/aprendizaje/sincronizar"}) public Progreso sincronizar(Authentication a,@Valid @RequestBody Progreso p){return new Progreso(avance.sincronizar(Long.valueOf(a.getName()),p.lecciones()));}
}
