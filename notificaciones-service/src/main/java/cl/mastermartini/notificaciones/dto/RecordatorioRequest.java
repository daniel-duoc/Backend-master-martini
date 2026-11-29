package cl.mastermartini.notificaciones.dto;
import jakarta.validation.constraints.*; import java.time.Instant;
public record RecordatorioRequest(@NotBlank @Size(max=255) String titulo,@NotBlank @Size(max=2000) String mensaje,@NotNull Instant programadoPara,@NotNull Boolean activo){}
