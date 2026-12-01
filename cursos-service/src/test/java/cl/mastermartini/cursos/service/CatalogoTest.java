package cl.mastermartini.cursos.service;
import org.junit.jupiter.api.Test; import static org.junit.jupiter.api.Assertions.*;
class CatalogoTest { private final Catalogo c=new Catalogo();
 @Test void nueveCursos(){assertEquals(9,c.listar().size());}
 @Test void veintisieteLecciones(){assertEquals(27,c.listar().stream().mapToInt(x->x.lecciones().size()).sum());}
 @Test void claveValida(){assertTrue(c.valida("curso-pasteleria:0"));}
 @Test void claveInvalida(){assertFalse(c.valida("curso-pasteleria:3"));}
 @Test void cursoAusente(){assertThrows(org.springframework.web.server.ResponseStatusException.class,()->c.obtener("ausente"));}
}
