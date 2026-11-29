package cl.mastermartini.notificaciones.model;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="recordatorios") public class Recordatorio {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private Long usuarioId;
 @Column(nullable=false,length=255) private String titulo;
 @Column(nullable=false,length=2000) private String mensaje;
 @Column(nullable=false) private Instant programadoPara;
 @Column(nullable=false) private boolean activo;
 protected Recordatorio(){} public Recordatorio(Long u,String t,String m,Instant p,boolean a){usuarioId=u;actualizar(t,m,p,a);}
 public void actualizar(String t,String m,Instant p,boolean a){titulo=t;mensaje=m;programadoPara=p;activo=a;}
 public Long getId(){return id;} public String getTitulo(){return titulo;} public String getMensaje(){return mensaje;} public Instant getProgramadoPara(){return programadoPara;} public boolean isActivo(){return activo;}
}
