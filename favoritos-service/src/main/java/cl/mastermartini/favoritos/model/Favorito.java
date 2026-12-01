package cl.mastermartini.favoritos.model;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="favoritos",uniqueConstraints=@UniqueConstraint(columnNames={"usuario_id","tipo","contenido_id"})) public class Favorito {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="usuario_id",nullable=false) private Long usuarioId;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private TipoContenido tipo;
 @Column(name="contenido_id",nullable=false,length=150) private String contenidoId;
 @Column(nullable=false,length=255) private String titulo;
 @Column(nullable=false) private Instant fechaAgregado;
 protected Favorito(){} public Favorito(Long u,TipoContenido t,String c,String titulo){usuarioId=u;tipo=t;contenidoId=c;this.titulo=titulo;fechaAgregado=Instant.now();}
 public Long getId(){return id;} public TipoContenido getTipo(){return tipo;} public String getContenidoId(){return contenidoId;} public String getTitulo(){return titulo;} public Instant getFechaAgregado(){return fechaAgregado;}
}
