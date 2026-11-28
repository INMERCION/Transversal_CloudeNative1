
package cl.duoc.kafka_admin_service.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CreateTopicRequest(

    @NotBlank(message = "El nombre del tópico es obligatorio")
    @Pattern(
        regexp = "^[a-zA-Z0-9._-]+$",
        message = "El nombre contiene caracteres no permitidos"
    )
    String name,

    @Min(value = 1, message = "Debe existir al menos una partición")
    @Max(value = 100, message = "Máximo 100 particiones")
    int partitions,

    @Min(value = 1, message = "La replicación mínima es 1")
    @Max(value = 3, message = "El máximo de réplicas es 3")
    short replicas

) {}
