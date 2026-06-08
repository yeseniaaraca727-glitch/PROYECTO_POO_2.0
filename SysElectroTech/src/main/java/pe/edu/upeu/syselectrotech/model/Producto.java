package pe.edu.upeu.syselectrotech.model;

import jakarta.validation.constraints.*;
import lombok.*;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class Producto {
    private Long idProducto;

    @NotBlank(message = "El nombre del producto es obligatorio")
    private String nombre;

    @NotNull(message = "El precio unitario es obligatorio")
    @Positive(message = "El precio debe ser mayor a 0")
    private Double pu;

    @NotNull(message = "El precio anterior es obligatorio")
    @PositiveOrZero
    private Double puOld;

    @NotNull(message = "La utilidad es obligatoria")
    @PositiveOrZero
    private Double utilidad;

    @NotNull(message = "El stock es obligatorio")
    @PositiveOrZero
    private Double stock;

    @NotNull(message = "El stock anterior es obligatorio")
    @PositiveOrZero
    private Double stockOld;

    @NotNull(message = "La categoría es obligatoria")
    private Categoria categoria;

    @NotNull(message = "La marca es obligatoria")
    private Marca marca;

    @NotNull(message = "La unidad de medida es obligatoria")
    private UnidadMedida unidadMedida;
}
