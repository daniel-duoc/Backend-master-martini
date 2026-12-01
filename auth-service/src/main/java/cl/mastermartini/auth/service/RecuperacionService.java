
package cl.mastermartini.auth.service;

import cl.mastermartini.auth.model.Credencial;
import cl.mastermartini.auth.model.EstadoRegistro;
import cl.mastermartini.auth.model.CodigoRecuperacion;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.HexFormat;
import java.util.Locale;

@Service
public class RecuperacionService {

    private final EntityManager entityManager;
    private final PasswordEncoder encoder;

    private final SecureRandom random = new SecureRandom();

    public RecuperacionService(
            EntityManager entityManager,
            PasswordEncoder encoder
    ) {
        this.entityManager = entityManager;
        this.encoder = encoder;
    }

    @Transactional
    public String generarCodigo(Long usuarioId) {

        Credencial usuario = entityManager.find(
                Credencial.class,
                usuarioId,
                LockModeType.PESSIMISTIC_WRITE
        );

        if (usuario == null ||
                usuario.getEstadoRegistro() != EstadoRegistro.ACTIVO) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Cuenta no disponible"
            );
        }

        byte[] bytes = new byte[16];
        random.nextBytes(bytes);

        String codigo = HexFormat.of()
                .formatHex(bytes);

        String hash = calcularHash(codigo);

        long expiracion = System.currentTimeMillis()
                + Duration.ofDays(30).toMillis();

        CodigoRecuperacion existente = entityManager.find(
                CodigoRecuperacion.class,
                usuarioId
        );

        if (existente == null) {

            entityManager.persist(
                    new CodigoRecuperacion(
                            usuarioId,
                            hash,
                            expiracion
                    )
            );

        } else {

            existente.renovar(hash, expiracion);
        }

        return codigo;
    }

    @Transactional
    public void cambiarPassword(
            String correo,
            String codigo,
            String password
    ) {

        if (password == null ||
                password.isBlank() ||
                password.length() < 8 ||
                password.getBytes(
                        StandardCharsets.UTF_8
                ).length > 72) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Contrasena no valida"
            );
        }

        String correoNormalizado = correo.trim()
                .toLowerCase(Locale.ROOT);

        Credencial usuario = entityManager.createQuery(
                        "SELECT c FROM Credencial c WHERE c.correo = :correo",
                        Credencial.class
                )
                .setParameter("correo", correoNormalizado)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getResultStream()
                .findFirst()
                .orElse(null);

        if (usuario == null ||
                usuario.getEstadoRegistro() != EstadoRegistro.ACTIVO) {

            throw codigoInvalido();
        }

        CodigoRecuperacion recuperacion = entityManager.find(
                CodigoRecuperacion.class,
                usuario.getId()
        );

        if (recuperacion == null ||
                recuperacion.getExpiraEn() <= System.currentTimeMillis()) {

            throw codigoInvalido();
        }

        String hash = calcularHash(
                codigo.trim().toLowerCase(Locale.ROOT)
        );

        boolean coincide = MessageDigest.isEqual(
                recuperacion.getCodigoHash()
                        .getBytes(StandardCharsets.UTF_8),
                hash.getBytes(StandardCharsets.UTF_8)
        );

        if (!coincide) {
            throw codigoInvalido();
        }

        usuario.setPasswordHash(
                encoder.encode(password)
        );

        // Invalidar el codigo despues de utilizarlo.
        entityManager.remove(recuperacion);
    }

    private ResponseStatusException codigoInvalido() {

        return new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Codigo de recuperacion invalido o vencido"
        );
    }

    private String calcularHash(String codigo) {

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            return HexFormat.of().formatHex(
                    digest.digest(
                            codigo.getBytes(StandardCharsets.UTF_8)
                    )
            );

        } catch (Exception e) {

            throw new IllegalStateException(
                    "No se pudo proteger el codigo",
                    e
            );
        }
    }
}
