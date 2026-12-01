
package cl.mastermartini.cursos.controller;

import cl.mastermartini.cursos.model.Constancia;
import cl.mastermartini.cursos.service.AvanceService;
import cl.mastermartini.cursos.service.Catalogo;
import cl.mastermartini.cursos.service.ConstanciaService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
public class CursosController {

 private final Catalogo catalogo;
 private final AvanceService avance;
 private final ConstanciaService constancias;

 public CursosController(
         Catalogo catalogo,
         AvanceService avance,
         ConstanciaService constancias
 ) {

  this.catalogo = catalogo;
  this.avance = avance;
  this.constancias = constancias;
 }

 public record Progreso(
         @NotNull
         @Size(max = 500)
         Set<@NotBlank @Size(max = 255) String> lecciones
 ) {}

 public record Evaluacion(
         List<Integer> respuestas
 ) {}

 public record ConstanciaResponse(
         String nombre,
         long fechaEmision
 ) {}

 // Listar todos los cursos.

 @GetMapping("/api/cursos")
 public List<Catalogo.Curso> listar() {
  return catalogo.listar();
 }

 // Consultar un curso.

 @GetMapping("/api/cursos/{id}")
 public Catalogo.Curso detalle(
         @PathVariable String id
 ) {
  return catalogo.obtener(id);
 }

 // Consultar las lecciones.

 @GetMapping("/api/cursos/{id}/lecciones")
 public List<Catalogo.Leccion> lecciones(
         @PathVariable String id
 ) {
  return catalogo.obtener(id).lecciones();
 }

 // Consultar el progreso del usuario.

 @GetMapping("/api/cursos/progreso")
 public Progreso progreso(
         Authentication authentication
 ) {

  Long usuarioId = Long.valueOf(
          authentication.getName()
  );

  return new Progreso(
          avance.leer(usuarioId)
  );
 }

 // Sincronizar el progreso.

 @PostMapping({
         "/api/cursos/progreso",
         "/api/me/aprendizaje/sincronizar"
 })
 public Progreso sincronizar(
         Authentication authentication,
         @Valid @RequestBody Progreso progreso
 ) {

  Long usuarioId = Long.valueOf(
          authentication.getName()
  );

  return new Progreso(
          avance.sincronizar(
                  usuarioId,
                  progreso.lecciones()
          )
  );
 }

 // Validar y emitir el certificado.

 @PostMapping({
         "/api/me/constancias/{curso}",
         "/api/cursos/{curso}/constancia"
 })
 public ConstanciaResponse emitirConstancia(
         Authentication authentication,
         @RequestHeader(HttpHeaders.AUTHORIZATION)
         String authorization,
         @PathVariable String curso,
         @RequestBody Evaluacion evaluacion
 ) {

  Long usuarioId = Long.valueOf(
          authentication.getName()
  );

  Constancia constancia =
          constancias.obtenerConstancia(
                  usuarioId,
                  curso,
                  evaluacion.respuestas(),
                  authorization
          );

  return new ConstanciaResponse(
          constancia.getNombre(),
          constancia.getFechaEmision()
  );
 }
}
