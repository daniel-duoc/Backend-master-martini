
package cl.mastermartini.cursos.service;

import cl.mastermartini.cursos.model.Constancia;
import cl.mastermartini.cursos.repository.ConstanciaRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class ConstanciaService {

    private final ConstanciaRepository repository;
    private final Catalogo catalogo;
    private final AvanceService avance;
    private final RestClient usuariosClient;

    public ConstanciaService(
            ConstanciaRepository repository,
            Catalogo catalogo,
            AvanceService avance,
            @Value("${usuarios.service.url:http://localhost:9102}")
            String usuariosUrl
    ) {

        this.repository = repository;
        this.catalogo = catalogo;
        this.avance = avance;

        SimpleClientHttpRequestFactory factory =
                new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(3000);
        factory.setReadTimeout(5000);

        this.usuariosClient = RestClient.builder()
                .baseUrl(usuariosUrl)
                .requestFactory(factory)
                .build();
    }

    public synchronized Constancia obtenerConstancia(
            Long usuarioId,
            String cursoId,
            List<Integer> respuestas,
            String authorization
    ) {

        Catalogo.Curso curso = catalogo.obtener(cursoId);

        // Recuperar un certificado emitido anteriormente.
        var existente = repository
                .findByUsuarioIdAndCursoId(usuarioId, cursoId);

        if (existente.isPresent()) {
            return existente.get();
        }

        // Comprobar el progreso almacenado en el servidor.
        Set<String> completadas = avance.leer(usuarioId);

        boolean cursoCompleto =
                !curso.lecciones().isEmpty() &&
                        curso.lecciones().stream().allMatch(
                                leccion -> completadas.contains(
                                        cursoId + ":" + leccion.indice()
                                )
                        );

        if (!cursoCompleto) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Debes completar todas las lecciones"
            );
        }

        // Validar la evaluación final.
        if (!respuestasCorrectas(
                curso.categoria(), respuestas
        )) {

            throw new ResponseStatusException(
                    HttpStatusCode.valueOf(422),
                    "Debes aprobar la evaluacion final"
            );
        }

        // Obtener el nombre real desde usuarios-service.
        String nombre = obtenerNombre(
                usuarioId,
                authorization
        );

        // Guardar el certificado en la base de datos.
        Constancia constancia = new Constancia(
                usuarioId,
                cursoId,
                nombre
        );

        return repository.saveAndFlush(constancia);
    }

    private boolean respuestasCorrectas(
            String categoria,
            List<Integer> respuestas
    ) {

        if (respuestas == null ||
                respuestas.size() != 2) {
            return false;
        }

        int primeraRespuesta = switch (categoria) {
            case "Chocolatería" -> 1;
            case "Pastelería" -> 0;
            case "Heladería" -> 2;
            default -> 1;
        };

        return respuestas.equals(
                List.of(primeraRespuesta, 2)
        );
    }

    private String obtenerNombre(
            Long usuarioId,
            String authorization
    ) {

        try {

            Map<?, ?> perfil = usuariosClient.get()
                    .uri("/api/usuarios/me")
                    .header(
                            HttpHeaders.AUTHORIZATION,
                            authorization
                    )
                    .retrieve()
                    .body(Map.class);

            if (perfil == null ||
                    !(perfil.get("id") instanceof Number id) ||
                    id.longValue() != usuarioId.longValue() ||
                    !(perfil.get("nombre") instanceof String nombre) ||
                    nombre.isBlank()) {

                throw new ResponseStatusException(
                        HttpStatus.SERVICE_UNAVAILABLE,
                        "No se pudo confirmar el perfil"
                );
            }

            return nombre.trim();

        } catch (RestClientException e) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "No se pudo consultar usuarios-service",
                    e
            );
        }
    }
}
