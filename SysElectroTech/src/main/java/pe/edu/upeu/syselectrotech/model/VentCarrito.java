package pe.edu.upeu.syselectrotech.model;

import lombok.*;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class VentCarrito {
    private Long idCarrito;
    private String dniruc;
    private Producto producto;
    private String nombreProducto;
    private Double cantidad;
    private Double punitario;
    private Double ptotal;
    private int estado;
    private Usuario usuario;
}
