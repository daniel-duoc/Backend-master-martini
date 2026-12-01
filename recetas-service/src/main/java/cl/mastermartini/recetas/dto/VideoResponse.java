package cl.mastermartini.recetas.dto;

import cl.mastermartini.recetas.model.NivelDificultad;

public record VideoResponse(

        String id,
        String titulo,
        CategoriaResponse categoria,
        NivelDificultad nivel,
        String youtubeId,
        String busquedaVideo

) {
}