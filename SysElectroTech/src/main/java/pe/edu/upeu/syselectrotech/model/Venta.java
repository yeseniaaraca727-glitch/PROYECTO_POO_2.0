package pe.edu.upeu.syselectrotech.model;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class Venta {
    private Long idVenta;
    private Double precioBase;
    private Double igv;
    private Double precioTotal;
    private Cliente cliente;
    private Usuario usuario;
    private String numDoc;
    private LocalDateTime fechaGener;
    private String serie;
    private String tipoDoc;
    private List<VentaDetalle> ventaDetalles;
}
