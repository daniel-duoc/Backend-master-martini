package cl.mastermartini.recetas.service;

import cl.mastermartini.recetas.dto.CategoriaResponse;
import cl.mastermartini.recetas.dto.FiltroContenidoRequest;
import cl.mastermartini.recetas.dto.VideoResponse;

import cl.mastermartini.recetas.model.Categoria;
import cl.mastermartini.recetas.model.NivelDificultad;
import cl.mastermartini.recetas.model.Video;

import cl.mastermartini.recetas.repository.VideoRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class VideoService {

    private final VideoRepository repository;

    public VideoService(VideoRepository repository) {
        this.repository = repository;
    }

    // Listar videos aplicando filtros
    public List<VideoResponse> listarVideos(
            FiltroContenidoRequest filtro
    ) {

        String categoria = filtro.categoria();
        String buscar = filtro.buscar();
        NivelDificultad nivel = filtro.nivel();

        List<Video> videos;

        // Aplicar los tres filtros
        if (categoria != null
                && buscar != null
                && nivel != null) {

            videos = repository
                    .findByCategoria_CodigoAndTituloContainingIgnoreCaseAndNivelOrderByTituloAsc(
                            categoria,
                            buscar,
                            nivel
                    );

            // Categoria y titulo
        } else if (categoria != null && buscar != null) {

            videos = repository
                    .findByCategoria_CodigoAndTituloContainingIgnoreCaseOrderByTituloAsc(
                            categoria,
                            buscar
                    );

            // Categoria y dificultad
        } else if (categoria != null && nivel != null) {

            videos = repository
                    .findByCategoria_CodigoAndNivelOrderByTituloAsc(
                            categoria,
                            nivel
                    );

            // Titulo y dificultad
        } else if (buscar != null && nivel != null) {

            videos = repository
                    .findByTituloContainingIgnoreCaseAndNivelOrderByTituloAsc(
                            buscar,
                            nivel
                    );

            // Solo categoria
        } else if (categoria != null) {

            videos = repository
                    .findByCategoria_CodigoOrderByTituloAsc(
                            categoria
                    );

            // Solo titulo
        } else if (buscar != null) {

            videos = repository
                    .findByTituloContainingIgnoreCaseOrderByTituloAsc(
                            buscar
                    );

            // Solo dificultad
        } else if (nivel != null) {

            videos = repository
                    .findByNivelOrderByTituloAsc(nivel);

            // Sin filtros
        } else {

            videos = repository
                    .findAllByOrderByTituloAsc();
        }

        return videos.stream()
                .map(this::convertirResponse)
                .toList();
    }

    // Consultar un video por su identificador
    public VideoResponse obtenerVideo(String id) {

        Video video = repository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Video no encontrado"
                        )
                );

        return convertirResponse(video);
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

    // Convertir video a DTO
    private VideoResponse convertirResponse(
            Video video
    ) {

        return new VideoResponse(
                video.getId(),
                video.getTitulo(),
                convertirCategoria(video.getCategoria()),
                video.getNivel(),
                video.getYoutubeId(),
                video.getBusquedaVideo()
        );
    }
}