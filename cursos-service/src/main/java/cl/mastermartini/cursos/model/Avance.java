package cl.mastermartini.cursos.model;
import jakarta.persistence.*;
@Entity @Table(name="avances",uniqueConstraints=@UniqueConstraint(columnNames={"usuario_id","leccion"})) public class Avance {
 @Id @Column(length=350) private String id;
 @Column(name="usuario_id",nullable=false) private Long usuarioId;
 @Column(nullable=false,length=255) private String leccion;
 protected Avance(){} public Avance(Long u,String l){id=u+":"+l;usuarioId=u;leccion=l;}
 public String getLeccion(){return leccion;}
}
