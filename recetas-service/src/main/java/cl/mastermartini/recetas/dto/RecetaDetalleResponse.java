package cl.mastermartini.recetas.dto;

import cl.mastermartini.recetas.model.NivelDificultad;

import java.util.List;

public record RecetaDetalleResponse(

        String id,
        String titulo,
        CategoriaResponse categoria,
        NivelDificultad nivel,
        String imagenUrl,
        String consultaImagen,
        List<String> ingredientes,
        List<String> pasos

) {
}