
package cl.mastermartini.usuarios.dto;

public record PerfilResponse(

        Long id,
        String nombre,
        String correo,
        String telefono,
        String tipoNegocio,
        String intereses,
        String foto,
        String nombreEmpresa,
        String direccionEmpresa,
        String cargoEmpresa,
        String descripcionEmpresa,
        String rutEmpresa,
        String tamanoEmpresa,
        Boolean declaraEmpresa

) {

    public PerfilResponse(
            Long id,
            String nombre,
            String correo,
            String telefono,
            String tipoNegocio,
            String intereses,
            String foto,
            String nombreEmpresa,
            String direccionEmpresa,
            String cargoEmpresa,
            String descripcionEmpresa
    ) {
        this(
                id,
                nombre,
                correo,
                telefono,
                tipoNegocio,
                intereses,
                foto,
                nombreEmpresa,
                direccionEmpresa,
                cargoEmpresa,
                descripcionEmpresa,
                null,
                null,
                null
        );
    }
}
