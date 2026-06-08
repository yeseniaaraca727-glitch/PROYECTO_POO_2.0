package pe.edu.upeu.syselectrotech.model;

import lombok.*;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class Emisor {
    private Long idEmisor;
    private String ruc;
    private String nombreComercial;
    private String ubigeo;
    private String domicilioFiscal;
    private String urbanizacion;
    private String departamento;
    private String provincia;
    private String distrito;
}
