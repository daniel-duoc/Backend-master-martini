package cl.mastermartini.recetas.service;

import cl.mastermartini.recetas.dto.CategoriaResponse;
import cl.mastermartini.recetas.dto.FiltroContenidoRequest;
import cl.mastermartini.recetas.dto.RecetaDetalleResponse;
import cl.mastermartini.recetas.dto.RecetaResumenResponse;

import cl.mastermartini.recetas.model.Categoria;
import cl.mastermartini.recetas.model.Ingrediente;
import cl.mastermartini.recetas.model.NivelDificultad;
import cl.mastermartini.recetas.model.PasoPreparacion;
import cl.mastermartini.recetas.model.Receta;

import cl.mastermartini.recetas.repository.RecetaRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class RecetaService {

    private final RecetaRepository repository;

    public RecetaService(RecetaRepository repository) {
        this.repository = repository;
    }

    // Listar recetas aplicando filtros
    public List<RecetaResumenResponse> listarRecetas(
            FiltroContenidoRequest filtro
    ) {

        String categoria = filtro.categoria();
        String buscar = filtro.buscar();
        NivelDificultad nivel = filtro.nivel();

        List<Receta> recetas;

        // Aplicar los tres filtros
        if (categoria != null
                && buscar != null
                && nivel != null) {

            recetas = repository
                    .findByCategoria_CodigoAndTituloContainingIgnoreCaseAndNivelOrderByTituloAsc(
                            categoria,
                            buscar,
                            nivel
                    );

            // Categoria y titulo
        } else if (categoria != null && buscar != null) {

            recetas = repository
                    .findByCategoria_CodigoAndTituloContainingIgnoreCaseOrderByTituloAsc(
                            categoria,
                            buscar
                    );

            // Categoria y dificultad
        } else if (categoria != null && nivel != null) {

            recetas = repository
                    .findByCategoria_CodigoAndNivelOrderByTituloAsc(
                            categoria,
                            nivel
                    );

            // Titulo y dificultad
        } else if (buscar != null && nivel != null) {

            recetas = repository
                    .findByTituloContainingIgnoreCaseAndNivelOrderByTituloAsc(
                            buscar,
                            nivel
                    );

            // Solo categoria
        } else if (categoria != null) {

            recetas = repository
                    .findByCategoria_CodigoOrderByTituloAsc(
                            categoria
                    );

            // Solo titulo
        } else if (buscar != null) {

            recetas = repository
                    .findByTituloContainingIgnoreCaseOrderByTituloAsc(
                            buscar
                    );

            // Solo dificultad
        } else if (nivel != null) {

            recetas = repository
                    .findByNivelOrderByTituloAsc(nivel);

            // Sin filtros
        } else {

            recetas = repository
                    .findAllByOrderByTituloAsc();
        }

        return recetas.stream()
                .map(this::convertirResumen)
                .toList();
    }

    // Consultar el detalle de una receta
    public RecetaDetalleResponse obtenerReceta(String id) {

        Receta receta = repository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Receta no encontrada"
                        )
                );

        return convertirDetalle(receta);
    }

    // Convertir categoria a DTO
    private CategoriaResponse convertirCategoria(
            Categoria categoria
    ) {

        return new CategoriaResponse(
                categoria.getId(),
                categoria.getNombre(),
                categoria.getCodigo()
        );
    }

    // Convertir receta a resumen
    private RecetaResumenResponse convertirResumen(
            Receta receta
    ) {

        return new RecetaResumenResponse(
                receta.getId(),
                receta.getTitulo(),
                convertirCategoria(receta.getCategoria()),
                receta.getNivel(),
                receta.getImagenUrl(),
                receta.getConsultaImagen()
        );
    }

    // Convertir receta a detalle completo
    private RecetaDetalleResponse convertirDetalle(
            Receta receta
    ) {

        List<String> ingredientes = receta.getIngredientes()
                .stream()
                .map(Ingrediente::getDescripcion)
                .toList();

        List<String> pasos = receta.getPasos()
                .stream()
                .map(PasoPreparacion::getDescripcion)
                .toList();

        return new RecetaDetalleResponse(
                receta.getId(),
                receta.getTitulo(),
                convertirCategoria(receta.getCategoria()),
                receta.getNivel(),
                receta.getImagenUrl(),
                receta.getConsultaImagen(),
                ingredientes,
                pasos
        );
    }
}
