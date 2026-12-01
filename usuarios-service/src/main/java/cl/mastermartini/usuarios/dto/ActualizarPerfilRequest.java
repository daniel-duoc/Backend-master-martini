
package cl.mastermartini.usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ActualizarPerfilRequest(

        @NotBlank
        @Size(max = 255)
        String nombre,

        @Size(max = 255)
        String telefono,

        @Size(max = 255)
        String tipoNegocio,

        @Size(max = 1000)
        String intereses,

        @Size(max = 2048)
        String foto,

        @Size(max = 255)
        String nombreEmpresa,

        @Size(max = 255)
        String direccionEmpresa,

        @Size(max = 255)
        String cargoEmpresa,

        @Size(max = 2000)
        String descripcionEmpresa,

        @Size(max = 30)
        String rutEmpresa,

        @Size(max = 80)
        String tamanoEmpresa,

        Boolean declaraEmpresa

) {

        public ActualizarPerfilRequest(
                String nombre,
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
                        nombre,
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
