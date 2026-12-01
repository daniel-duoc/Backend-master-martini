
package cl.mastermartini.usuarios.service;

import cl.mastermartini.usuarios.dto.ActualizarPerfilRequest;
import cl.mastermartini.usuarios.dto.CrearPerfilRequest;
import cl.mastermartini.usuarios.dto.PerfilResponse;
import cl.mastermartini.usuarios.model.PerfilUsuario;
import cl.mastermartini.usuarios.repository.PerfilUsuarioRepository;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

@Service
public class PerfilUsuarioService {

    private final PerfilUsuarioRepository repository;
    private final PerfilTransaccionalService perfilTransaccional;

    public PerfilUsuarioService(
            PerfilUsuarioRepository repository,
            PerfilTransaccionalService perfilTransaccional
    ) {
        this.repository = repository;
        this.perfilTransaccional = perfilTransaccional;
    }

    // Crear o recuperar un perfil de usuario.
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public PerfilResponse crearPerfil(CrearPerfilRequest request) {

        String correo = request.correo()
                .trim()
                .toLowerCase(Locale.ROOT);

        String nombre = request.nombre().trim();

        PerfilUsuario existente = repository.findById(request.id())
                .orElse(null);

        if (existente != null) {
            return validarPerfilExistente(existente, correo);
        }

        // Verificar que el correo no pertenezca a otro usuario.
        if (repository.existsByCorreo(correo)) {

            PerfilUsuario recuperado = repository.findById(request.id())
                    .orElse(null);

            if (recuperado != null) {
                return validarPerfilExistente(recuperado, correo);
            }

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El correo ya esta registrado"
            );
        }

        try {

            PerfilUsuario guardado =
                    perfilTransaccional.insertarPerfil(
                            request.id(),
                            nombre,
                            correo
                    );

            return convertirResponse(guardado);

        } catch (DataIntegrityViolationException e) {

            PerfilUsuario recuperado = repository.findById(request.id())
                    .orElse(null);

            if (recuperado != null) {

                return validarPerfilExistente(
                        recuperado,
                        correo
                );
            }

            if (repository.existsByCorreo(correo)) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "El correo ya esta registrado",
                        e
                );
            }

            throw e;
        }
    }

    // Validar que el perfil corresponda al mismo usuario.
    private PerfilResponse validarPerfilExistente(
            PerfilUsuario perfil,
            String correo
    ) {

        if (correo.equals(perfil.getCorreo())) {
            return convertirResponse(perfil);
        }

        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El identificador pertenece a otro usuario"
        );
    }

    // Obtener el perfil del usuario.
    @Transactional(readOnly = true)
    public PerfilResponse obtenerPerfil(Long usuarioId) {

        PerfilUsuario perfil = buscarPerfil(usuarioId);

        return convertirResponse(perfil);
    }

    // Actualizar los datos personales y empresariales.
    @Transactional
    public PerfilResponse actualizarPerfil(
            Long usuarioId,
            ActualizarPerfilRequest request
    ) {

        PerfilUsuario perfil = buscarPerfil(usuarioId);

        // Datos personales.
        perfil.setNombre(request.nombre().trim());
        perfil.setTelefono(request.telefono());
        perfil.setIntereses(request.intereses());
        perfil.setFoto(request.foto());

        // Datos empresariales.
        perfil.setTipoNegocio(request.tipoNegocio());
        perfil.setNombreEmpresa(request.nombreEmpresa());
        perfil.setDireccionEmpresa(request.direccionEmpresa());
        perfil.setCargoEmpresa(request.cargoEmpresa());
        perfil.setDescripcionEmpresa(request.descripcionEmpresa());

        // Nuevos campos empresariales.
        if (request.rutEmpresa() != null) {

            String rut = request.rutEmpresa().trim();

            if (!rut.isEmpty() && !rutValido(rut)) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "El RUT de la empresa no es valido"
                );
            }

            perfil.setRutEmpresa(rut);
        }

        if (request.tamanoEmpresa() != null) {

            perfil.setTamanoEmpresa(
                    request.tamanoEmpresa().trim()
            );
        }

        if (request.declaraEmpresa() != null) {

            perfil.setDeclaraEmpresa(
                    request.declaraEmpresa()
            );
        }

        // Limpiar los datos empresariales cuando el
        // usuario indica expresamente que no tiene empresa.
        if (Boolean.FALSE.equals(request.declaraEmpresa())) {

            perfil.setNombreEmpresa("");
            perfil.setDireccionEmpresa("");
            perfil.setTipoNegocio("");
            perfil.setCargoEmpresa("");
            perfil.setDescripcionEmpresa("");
            perfil.setRutEmpresa("");
            perfil.setTamanoEmpresa("");
        }

        // Guardar todos los cambios en la base de datos.
        PerfilUsuario actualizado = repository.save(perfil);

        return convertirResponse(actualizado);
    }

    // Validar el digito verificador del RUT chileno.
    private boolean rutValido(String rut) {

        String limpio = rut
                .replace(".", "")
                .replace("-", "")
                .replace(" ", "")
                .toUpperCase(Locale.ROOT);

        if (!limpio.matches("[0-9]{7,8}[0-9K]")) {
            return false;
        }

        String numero = limpio.substring(
                0,
                limpio.length() - 1
        );

        char digito = limpio.charAt(
                limpio.length() - 1
        );

        int suma = 0;
        int multiplicador = 2;

        for (int i = numero.length() - 1; i >= 0; i--) {

            suma += Character.getNumericValue(
                    numero.charAt(i)
            ) * multiplicador;

            multiplicador++;

            if (multiplicador > 7) {
                multiplicador = 2;
            }
        }

        int resultado = 11 - (suma % 11);

        char esperado;

        if (resultado == 11) {
            esperado = '0';
        } else if (resultado == 10) {
            esperado = 'K';
        } else {
            esperado = Character.forDigit(resultado, 10);
        }

        return digito == esperado;
    }

    // Buscar un perfil por su identificador.
    private PerfilUsuario buscarPerfil(Long usuarioId) {

        return repository.findById(usuarioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Perfil de usuario no encontrado"
                ));
    }

    // Convertir la entidad en una respuesta para Android.
    private PerfilResponse convertirResponse(PerfilUsuario perfil) {

        return new PerfilResponse(
                perfil.getId(),
                perfil.getNombre(),
                perfil.getCorreo(),
                perfil.getTelefono(),
                perfil.getTipoNegocio(),
                perfil.getIntereses(),
                perfil.getFoto(),
                perfil.getNombreEmpresa(),
                perfil.getDireccionEmpresa(),
                perfil.getCargoEmpresa(),
                perfil.getDescripcionEmpresa(),
                perfil.getRutEmpresa(),
                perfil.getTamanoEmpresa(),
                perfil.getDeclaraEmpresa()
        );
    }
}
