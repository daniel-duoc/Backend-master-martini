package cl.mastermartini.recetas.dto;

import cl.mastermartini.recetas.model.NivelDificultad;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FiltroContenidoRequestTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void configurar() {

        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void cerrar() {

        factory.close();
    }

    private void comprobarValido(
            FiltroContenidoRequest request
    ) {

        assertTrue(
                validator.validate(request).isEmpty()
        );
    }

    private void comprobarError(
            FiltroContenidoRequest request,
            String campo
    ) {

        assertTrue(
                validator.validate(request)
                        .stream()
                        .anyMatch(error ->
                                error.getPropertyPath()
                                        .toString()
                                        .equals(campo)
                        )
        );
    }

    // PU-DTO-REC-01: Aceptar filtros nulos
    @Test
    void aceptarFiltrosNulos() {

        comprobarValido(
                new FiltroContenidoRequest(null, null, null)
        );
    }

    // PU-DTO-REC-02: Aceptar categoria valida
    @Test
    void aceptarCategoriaValida() {

        comprobarValido(
                new FiltroContenidoRequest(
                        "chocolateria", null, null
                )
        );
    }

    // PU-DTO-REC-03: Aceptar categoria con guiones
    @Test
    void aceptarCategoriaConGuiones() {

        comprobarValido(
                new FiltroContenidoRequest(
                        "masas-de-hoja", null, null
                )
        );
    }

    // PU-DTO-REC-04: Normalizar mayusculas
    @Test
    void normalizarMayusculas() {

        FiltroContenidoRequest request =
                new FiltroContenidoRequest(
                        "CHOCOLATERIA", null, null
                );

        assertEquals("chocolateria", request.categoria());

        comprobarValido(request);
    }

    // PU-DTO-REC-05: Eliminar espacios externos
    @Test
    void eliminarEspaciosCategoria() {

        FiltroContenidoRequest request =
                new FiltroContenidoRequest(
                        "  galletas  ", null, null
                );

        assertEquals("galletas", request.categoria());
    }

    // PU-DTO-REC-06: Normalizar categoria vacia
    @Test
    void normalizarCategoriaVacia() {

        FiltroContenidoRequest request =
                new FiltroContenidoRequest("", null, null);

        assertNull(request.categoria());
    }

    // PU-DTO-REC-07: Normalizar categoria con espacios
    @Test
    void normalizarCategoriaConEspacios() {

        FiltroContenidoRequest request =
                new FiltroContenidoRequest("   ", null, null);

        assertNull(request.categoria());
    }

    // PU-DTO-REC-08: Rechazar espacios internos
    @Test
    void rechazarEspaciosInternos() {

        comprobarError(
                new FiltroContenidoRequest(
                        "masas de hoja", null, null
                ),
                "categoria"
        );
    }

    // PU-DTO-REC-09: Rechazar caracteres especiales
    @Test
    void rechazarCaracteresEspeciales() {

        comprobarError(
                new FiltroContenidoRequest(
                        "galletas@123", null, null
                ),
                "categoria"
        );
    }

    // PU-DTO-REC-10: Rechazar guion inicial
    @Test
    void rechazarGuionInicial() {

        comprobarError(
                new FiltroContenidoRequest(
                        "-galletas", null, null
                ),
                "categoria"
        );
    }

    // PU-DTO-REC-11: Rechazar guion final
    @Test
    void rechazarGuionFinal() {

        comprobarError(
                new FiltroContenidoRequest(
                        "galletas-", null, null
                ),
                "categoria"
        );
    }

    // PU-DTO-REC-12: Rechazar guiones consecutivos
    @Test
    void rechazarGuionesConsecutivos() {

        comprobarError(
                new FiltroContenidoRequest(
                        "masas--hoja", null, null
                ),
                "categoria"
        );
    }

    // PU-DTO-REC-13: Aceptar categoria de 100 caracteres
    @Test
    void aceptarLongitudMaximaCategoria() {

        comprobarValido(
                new FiltroContenidoRequest(
                        "a".repeat(100), null, null
                )
        );
    }

    // PU-DTO-REC-14: Rechazar categoria de 101 caracteres
    @Test
    void rechazarCategoriaDemasiadoLarga() {

        comprobarError(
                new FiltroContenidoRequest(
                        "a".repeat(101), null, null
                ),
                "categoria"
        );
    }

    // PU-DTO-REC-15: Aceptar busqueda valida
    @Test
    void aceptarBusquedaValida() {

        comprobarValido(
                new FiltroContenidoRequest(
                        null, "chocolate", null
                )
        );
    }

    // PU-DTO-REC-16: Aceptar busqueda con tildes
    @Test
    void aceptarBusquedaConTildes() {

        comprobarValido(
                new FiltroContenidoRequest(
                        null, "Torta de Limón", null
                )
        );
    }

    // PU-DTO-REC-17: Normalizar busqueda vacia
    @Test
    void normalizarBusquedaVacia() {

        FiltroContenidoRequest request =
                new FiltroContenidoRequest(null, "", null);

        assertNull(request.buscar());
    }

    // PU-DTO-REC-18: Normalizar busqueda con espacios
    @Test
    void normalizarBusquedaConEspacios() {

        FiltroContenidoRequest request =
                new FiltroContenidoRequest(null, "   ", null);

        assertNull(request.buscar());
    }

    // PU-DTO-REC-19: Aceptar busqueda de 255 caracteres
    @Test
    void aceptarLongitudMaximaBusqueda() {

        comprobarValido(
                new FiltroContenidoRequest(
                        null, "a".repeat(255), null
                )
        );
    }

    // PU-DTO-REC-20: Rechazar busqueda de 256 caracteres
    @Test
    void rechazarBusquedaDemasiadoLarga() {

        comprobarError(
                new FiltroContenidoRequest(
                        null, "a".repeat(256), null
                ),
                "buscar"
        );
    }

    // PU-DTO-REC-21: Aceptar nivel basico
    @Test
    void aceptarNivelBasico() {

        comprobarValido(
                new FiltroContenidoRequest(
                        null, null, NivelDificultad.BASICO
                )
        );
    }

    // PU-DTO-REC-22: Aceptar nivel intermedio
    @Test
    void aceptarNivelIntermedio() {

        comprobarValido(
                new FiltroContenidoRequest(
                        null, null, NivelDificultad.INTERMEDIO
                )
        );
    }

    // PU-DTO-REC-23: Aceptar nivel avanzado
    @Test
    void aceptarNivelAvanzado() {

        comprobarValido(
                new FiltroContenidoRequest(
                        null, null, NivelDificultad.AVANZADO
                )
        );
    }

    // PU-DTO-REC-24: Aceptar todos los filtros
    @Test
    void aceptarTodosLosFiltros() {

        comprobarValido(
                new FiltroContenidoRequest(
                        "chocolateria",
                        "chocolate",
                        NivelDificultad.INTERMEDIO
                )
        );
    }

    // PU-DTO-REC-25: Detectar multiples errores
    @Test
    void detectarMultiplesErrores() {

        FiltroContenidoRequest request =
                new FiltroContenidoRequest(
                        "categoria@invalida",
                        "a".repeat(256),
                        NivelDificultad.BASICO
                );

        comprobarError(request, "categoria");
        comprobarError(request, "buscar");
    }
}
