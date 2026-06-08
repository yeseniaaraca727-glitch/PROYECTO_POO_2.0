package pe.edu.upeu.syselectrotech.model;

import lombok.*;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class UnidadMedida {
    private Long idUnidad;
    private String nombreMedida;
}
