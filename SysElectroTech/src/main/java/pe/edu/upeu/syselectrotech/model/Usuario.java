package pe.edu.upeu.syselectrotech.model;

import lombok.*;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class Usuario {
    private Long idUsuario;
    private String usuario;
    private String clave;
    private String estado;
    private Perfil idPerfil;
}
