package pe.edu.upeu.syselectrotech.model;

import lombok.*;
import pe.edu.upeu.syselectrotech.enums.TipoDocumento;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class Cliente {
    private String dniruc;
    private String nombres;
    private String repLegal;
    private TipoDocumento tipoDocumento;
}
