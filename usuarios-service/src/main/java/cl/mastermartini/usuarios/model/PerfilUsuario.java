
package cl.mastermartini.usuarios.model;

import jakarta.persistence.*;

@Entity
@Table(name = "perfiles_usuarios")
public class PerfilUsuario {

    @Id
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false, unique = true)
    private String correo;

    private String telefono;
    private String tipoNegocio;

    @Column(length = 1000)
    private String intereses;

    @Column(length = 2048)
    private String foto;

    private String nombreEmpresa;
    private String direccionEmpresa;
    private String cargoEmpresa;

    @Column(length = 2000)
    private String descripcionEmpresa;

    @Column(name = "rut_empresa", length = 30)
    private String rutEmpresa;

    @Column(name = "tamano_empresa", length = 80)
    private String tamanoEmpresa;

    @Column(name = "declara_empresa")
    private Boolean declaraEmpresa;

    public PerfilUsuario() {
    }

    public PerfilUsuario(
            Long id,
            String nombre,
            String correo
    ) {
        this.id = id;
        this.nombre = nombre;
        this.correo = correo;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getTipoNegocio() {
        return tipoNegocio;
    }

    public void setTipoNegocio(String tipoNegocio) {
        this.tipoNegocio = tipoNegocio;
    }

    public String getIntereses() {
        return intereses;
    }

    public void setIntereses(String intereses) {
        this.intereses = intereses;
    }

    public String getFoto() {
        return foto;
    }

    public void setFoto(String foto) {
        this.foto = foto;
    }

    public String getNombreEmpresa() {
        return nombreEmpresa;
    }

    public void setNombreEmpresa(String nombreEmpresa) {
        this.nombreEmpresa = nombreEmpresa;
    }

    public String getDireccionEmpresa() {
        return direccionEmpresa;
    }

    public void setDireccionEmpresa(String direccionEmpresa) {
        this.direccionEmpresa = direccionEmpresa;
    }

    public String getCargoEmpresa() {
        return cargoEmpresa;
    }

    public void setCargoEmpresa(String cargoEmpresa) {
        this.cargoEmpresa = cargoEmpresa;
    }

    public String getDescripcionEmpresa() {
        return descripcionEmpresa;
    }

    public void setDescripcionEmpresa(String descripcionEmpresa) {
        this.descripcionEmpresa = descripcionEmpresa;
    }

    public String getRutEmpresa() {
        return rutEmpresa;
    }

    public void setRutEmpresa(String rutEmpresa) {
        this.rutEmpresa = rutEmpresa;
    }

    public String getTamanoEmpresa() {
        return tamanoEmpresa;
    }

    public void setTamanoEmpresa(String tamanoEmpresa) {
        this.tamanoEmpresa = tamanoEmpresa;
    }

    public Boolean getDeclaraEmpresa() {
        return declaraEmpresa;
    }

    public void setDeclaraEmpresa(Boolean declaraEmpresa) {
        this.declaraEmpresa = declaraEmpresa;
    }
}
