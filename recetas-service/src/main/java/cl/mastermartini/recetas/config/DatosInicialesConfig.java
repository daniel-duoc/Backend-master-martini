package cl.mastermartini.recetas.config;

import cl.mastermartini.recetas.model.*;
import cl.mastermartini.recetas.repository.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Configuration
@ConditionalOnProperty(
        name = "catalogo.carga-inicial",
        havingValue = "true",
        matchIfMissing = true
)
public class DatosInicialesConfig implements ApplicationRunner {

    private static final Logger logger =
            LoggerFactory.getLogger(DatosInicialesConfig.class);

    private final CategoriaRepository categoriaRepository;
    private final RecetaRepository recetaRepository;
    private final VideoRepository videoRepository;
    private final ObjectMapper objectMapper;

    public DatosInicialesConfig(
            CategoriaRepository categoriaRepository,
            RecetaRepository recetaRepository,
            VideoRepository videoRepository,
            ObjectMapper objectMapper
    ) {
        this.categoriaRepository = categoriaRepository;
        this.recetaRepository = recetaRepository;
        this.videoRepository = videoRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void run(ApplicationArguments args) throws Exception {

        Map<String, Categoria> categorias = cargarCategorias();

        int recetasInsertadas = cargarRecetas(categorias);
        int videosInsertados = cargarVideos(categorias);

        logger.info(
                "Catalogo procesado: {} categorias, {} recetas nuevas y {} videos nuevos",
                categorias.size(),
                recetasInsertadas,
                videosInsertados
        );
    }

    private Map<String, Categoria> cargarCategorias()
            throws Exception {

        CategoriaDato[] datos = leerJson(
                "datos/categorias.json",
                CategoriaDato[].class
        );

        Map<String, Categoria> categorias = new HashMap<>();

        for (CategoriaDato dato : datos) {

            Categoria categoria = categoriaRepository
                    .findByCodigo(dato.codigo())
                    .orElseGet(() ->
                            categoriaRepository.save(
                                    new Categoria(
                                            dato.nombre(),
                                            dato.codigo()
                                    )
                            )
                    );

            categorias.put(dato.codigo(), categoria);
        }

        return categorias;
    }

    private int cargarRecetas(
            Map<String, Categoria> categorias
    ) throws Exception {

        RecetaDato[] datos = leerJson(
                "datos/recetas.json",
                RecetaDato[].class
        );

        int insertadas = 0;

        for (RecetaDato dato : datos) {

            // No sobrescribir recetas existentes
            if (recetaRepository.existsById(dato.id())) {
                continue;
            }

            Categoria categoria = obtenerCategoria(
                    categorias,
                    dato.categoriaCodigo()
            );

            Receta receta = new Receta(
                    dato.id(),
                    dato.titulo(),
                    categoria,
                    NivelDificultad.valueOf(dato.nivel()),
                    dato.imagenUrl(),
                    dato.consultaImagen()
            );

            int ordenIngrediente = 1;

            for (String descripcion : dato.ingredientes()) {

                receta.agregarIngrediente(
                        new Ingrediente(
                                ordenIngrediente++,
                                descripcion
                        )
                );
            }

            int ordenPaso = 1;

            for (String descripcion : dato.pasos()) {

                receta.agregarPaso(
                        new PasoPreparacion(
                                ordenPaso++,
                                descripcion
                        )
                );
            }

            recetaRepository.save(receta);

            insertadas++;
        }

        return insertadas;
    }

    private int cargarVideos(
            Map<String, Categoria> categorias
    ) throws Exception {

        VideoDato[] datos = leerJson(
                "datos/videos.json",
                VideoDato[].class
        );

        int insertados = 0;

        for (VideoDato dato : datos) {

            // No sobrescribir videos existentes
            if (videoRepository.existsById(dato.id())) {
                continue;
            }

            Categoria categoria = obtenerCategoria(
                    categorias,
                    dato.categoriaCodigo()
            );

            Video video = new Video(
                    dato.id(),
                    dato.titulo(),
                    categoria,
                    NivelDificultad.valueOf(dato.nivel()),
                    dato.youtubeId(),
                    dato.busquedaVideo()
            );

            videoRepository.save(video);

            insertados++;
        }

        return insertados;
    }

    private Categoria obtenerCategoria(
            Map<String, Categoria> categorias,
            String codigo
    ) {

        Categoria categoria = categorias.get(codigo);

        if (categoria == null) {
            throw new IllegalStateException(
                    "Categoria no encontrada: " + codigo
            );
        }

        return categoria;
    }

    private <T> T leerJson(
            String ruta,
            Class<T> tipo
    ) throws Exception {

        ClassPathResource recurso =
                new ClassPathResource(ruta);

        try (InputStream input = recurso.getInputStream()) {

            return objectMapper.readValue(input, tipo);
        }
    }

    public record CategoriaDato(
            String nombre,
            String codigo
    ) {}

    public record RecetaDato(
            String id,
            String titulo,
            String categoriaCodigo,
            String nivel,
            String imagenUrl,
            String consultaImagen,
            List<String> ingredientes,
            List<String> pasos
    ) {}

    public record VideoDato(
            String id,
            String titulo,
            String categoriaCodigo,
            String nivel,
            String youtubeId,
            String busquedaVideo
    ) {}
}
