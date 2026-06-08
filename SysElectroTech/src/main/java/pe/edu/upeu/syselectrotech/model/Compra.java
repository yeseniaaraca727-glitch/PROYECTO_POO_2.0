package pe.edu.upeu.syselectrotech.model;

import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class Compra {
    private Long idCompra;
    private Double precioBase;
    private Double igv;
    private Double precioTotal;
    private Proveedor proveedor;
    private Usuario usuario;
    private String serie;
    private String numDoc;
    private LocalDate fechaComp;
    private String tipoDoc;
    private LocalDateTime fechaReg;
    private List<CompraDetalle> compraDetalles;
}
