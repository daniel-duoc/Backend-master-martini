package cl.mastermartini.recetas.controller;

import cl.mastermartini.recetas.dto.FiltroContenidoRequest;
import cl.mastermartini.recetas.dto.RecetaDetalleResponse;
import cl.mastermartini.recetas.dto.RecetaResumenResponse;
import cl.mastermartini.recetas.service.RecetaService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/recetas")
public class RecetaController {

    private final RecetaService service;

    public RecetaController(RecetaService service) {
        this.service = service;
    }

    // Listar recetas con filtros opcionales
    @GetMapping
    public ResponseEntity<List<RecetaResumenResponse>> listarRecetas(

            @Valid
            @ModelAttribute
            FiltroContenidoRequest filtro

    ) {

        return ResponseEntity.ok(
                service.listarRecetas(filtro)
        );
    }

    // Consultar el detalle de una receta
    @GetMapping("/{id}")
    public ResponseEntity<RecetaDetalleResponse> obtenerReceta(

            @PathVariable("id") String id

    ) {

        return ResponseEntity.ok(
                service.obtenerReceta(id)
        );
    }
}
