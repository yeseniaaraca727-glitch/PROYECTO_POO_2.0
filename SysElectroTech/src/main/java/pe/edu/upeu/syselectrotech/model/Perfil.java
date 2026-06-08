package pe.edu.upeu.syselectrotech.model;

import lombok.*;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class Perfil {
    private Long idPerfil;
    private String nombre;
    private String codigo;
}
