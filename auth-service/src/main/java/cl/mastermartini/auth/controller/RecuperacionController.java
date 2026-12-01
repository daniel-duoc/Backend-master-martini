
package cl.mastermartini.auth.controller;

import cl.mastermartini.auth.security.JwtService;
import cl.mastermartini.auth.service.RecuperacionService;

import io.jsonwebtoken.JwtException;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
public class RecuperacionController {

    private final RecuperacionService recuperacion;
    private final JwtService jwtService;

    public RecuperacionController(
            RecuperacionService recuperacion,
            JwtService jwtService
    ) {

        this.recuperacion = recuperacion;
        this.jwtService = jwtService;
    }

    public record ResetRequest(

            @NotBlank
            @Email
            @Size(max = 255)
            String correo,

            @NotBlank
            @Pattern(regexp = "[a-fA-F0-9]{32}")
            String codigo,

            @NotBlank
            @Size(min = 8, max = 72)
            String password

    ) {}

    @PostMapping("/api/me/recovery")
    public ResponseEntity<Map<String, String>> generarCodigo(

            @RequestHeader(
                    value = HttpHeaders.AUTHORIZATION,
                    required = false
            )
            String authorization

    ) {

        Long usuarioId = autenticar(authorization);

        String codigo = recuperacion.generarCodigo(usuarioId);

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(Map.of("codigo", codigo));
    }

    @PostMapping("/api/auth/reset")
    public ResponseEntity<Void> cambiarPassword(
            @Valid @RequestBody ResetRequest request
    ) {

        recuperacion.cambiarPassword(
                request.correo(),
                request.codigo(),
                request.password()
        );

        return ResponseEntity.noContent().build();
    }

    private Long autenticar(String authorization) {

        if (authorization == null ||
                !authorization.regionMatches(
                        true, 0, "Bearer ", 0, 7
                )) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Autenticacion requerida"
            );
        }

        try {

            return jwtService.obtenerUsuarioId(
                    authorization.substring(7)
            );

        } catch (JwtException | IllegalArgumentException e) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Token invalido o expirado"
            );
        }
    }
}
