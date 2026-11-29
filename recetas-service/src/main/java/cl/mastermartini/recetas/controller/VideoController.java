package cl.mastermartini.recetas.controller;

import cl.mastermartini.recetas.dto.FiltroContenidoRequest;
import cl.mastermartini.recetas.dto.VideoResponse;
import cl.mastermartini.recetas.service.VideoService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/videos")
public class VideoController {

    private final VideoService service;

    public VideoController(VideoService service) {
        this.service = service;
    }

    // Listar videos con filtros opcionales
    @GetMapping
    public ResponseEntity<List<VideoResponse>> listarVideos(

            @Valid
            @ModelAttribute
            FiltroContenidoRequest filtro

    ) {

        return ResponseEntity.ok(
                service.listarVideos(filtro)
        );
    }

    // Consultar un video por su identificador
    @GetMapping("/{id}")
    public ResponseEntity<VideoResponse> obtenerVideo(

            @PathVariable("id") String id

    ) {

        return ResponseEntity.ok(
                service.obtenerVideo(id)
        );
    }
}