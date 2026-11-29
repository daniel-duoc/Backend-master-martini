package cl.mastermartini.recetas.dto;

import cl.mastermartini.recetas.model.NivelDificultad;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Locale;

public record FiltroContenidoRequest(

        @Size(
                max = 100,
                message = "La categoria no puede superar los 100 caracteres"
        )
        @Pattern(
                regexp = "^[a-z0-9]+(?:-[a-z0-9]+)*$",
                message = "El codigo de categoria no es valido"
        )
        String categoria,

        @Size(
                max = 255,
                message = "La busqueda no puede superar los 255 caracteres"
        )
        String buscar,

        NivelDificultad nivel

) {

    public FiltroContenidoRequest {

        if (categoria != null) {

            categoria = categoria.trim()
                    .toLowerCase(Locale.ROOT);

            if (categoria.isBlank()) {
                categoria = null;
            }
        }

        if (buscar != null) {

            buscar = buscar.trim();

            if (buscar.isBlank()) {
                buscar = null;
            }
        }
    }
}