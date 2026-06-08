package pe.edu.upeu.syselectrotech.service;

import pe.edu.upeu.syselectrotech.model.Usuario;

import java.util.Optional;

public interface IUsuarioService extends ICrudGenericoService<Usuario, Long>{
    Optional<Usuario> loginUsuario(String usuario, String clave);
}
