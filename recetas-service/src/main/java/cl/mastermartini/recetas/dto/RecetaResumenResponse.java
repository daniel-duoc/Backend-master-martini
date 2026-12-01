package cl.mastermartini.recetas.dto;

import cl.mastermartini.recetas.model.NivelDificultad;

public record RecetaResumenResponse(

        String id,
        String titulo,
        CategoriaResponse categoria,
        NivelDificultad nivel,
        String imagenUrl,
        String consultaImagen

) {
}