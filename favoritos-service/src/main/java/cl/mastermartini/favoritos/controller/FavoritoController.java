package cl.mastermartini.favoritos.controller;
import cl.mastermartini.favoritos.model.*; import cl.mastermartini.favoritos.service.*; import java.util.*; import jakarta.validation.Valid; import jakarta.validation.constraints.*; import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*; import org.springframework.http.HttpStatus;
@RestController @RequestMapping("/api/favoritos") public class FavoritoController {
 private final FavoritoService service; public FavoritoController(FavoritoService s){service=s;}
 public record Entrada(@NotNull TipoContenido tipo,@NotBlank @Size(max=150) @Pattern(regexp="[A-Za-z0-9_-]+") String contenidoId){}
 @GetMapping public List<Favorito> listar(Authentication a){return service.listar(Long.valueOf(a.getName()));}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public Favorito agregar(Authentication a,@RequestHeader("Authorization") String token,@Valid @RequestBody Entrada e){return service.agregar(Long.valueOf(a.getName()),e.tipo(),e.contenidoId(),token);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void eliminar(Authentication a,@PathVariable Long id){service.eliminar(Long.valueOf(a.getName()),id);}
}
