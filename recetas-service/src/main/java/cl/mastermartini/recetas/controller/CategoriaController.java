package cl.mastermartini.recetas.controller;

import cl.mastermartini.recetas.dto.CategoriaResponse;
import cl.mastermartini.recetas.service.CategoriaService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/recetas/categorias")
public class CategoriaController {

    private final CategoriaService service;

    public CategoriaController(CategoriaService service) {
        this.service = service;
    }

    // Listar todas las categorias
    @GetMapping
    public ResponseEntity<List<CategoriaResponse>> listarCategorias() {

        return ResponseEntity.ok(
                service.listarCategorias()
        );
    }
}