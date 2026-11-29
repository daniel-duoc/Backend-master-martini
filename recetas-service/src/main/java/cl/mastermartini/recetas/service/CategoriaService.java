package cl.mastermartini.recetas.service;

import cl.mastermartini.recetas.dto.CategoriaResponse;
import cl.mastermartini.recetas.model.Categoria;
import cl.mastermartini.recetas.repository.CategoriaRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CategoriaService {

    private final CategoriaRepository repository;

    public CategoriaService(
            CategoriaRepository repository
    ) {
        this.repository = repository;
    }

    // Listar todas las categorias
    public List<CategoriaResponse> listarCategorias() {

        return repository.findAllByOrderByNombreAsc()
                .stream()
                .map(this::convertirResponse)
                .toList();
    }

    // Convertir entidad a DTO
    private CategoriaResponse convertirResponse(
            Categoria categoria
    ) {

        return new CategoriaResponse(
                categoria.getId(),
                categoria.getNombre(),
                categoria.getCodigo()
        );
    }
}