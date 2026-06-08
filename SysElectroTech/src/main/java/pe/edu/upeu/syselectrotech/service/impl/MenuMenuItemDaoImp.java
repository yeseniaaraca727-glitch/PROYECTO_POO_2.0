package pe.edu.upeu.syselectrotech.service.impl;

import pe.edu.upeu.syselectrotech.dto.MenuMenuItenTO;
import pe.edu.upeu.syselectrotech.service.IMenuMenuItemDao;

import java.util.*;

public class MenuMenuItemDaoImp implements IMenuMenuItemDao {

    @Override
    public List<MenuMenuItenTO> listaAccesos(String perfil, Properties idioma) {
        List<MenuMenuItenTO> lista = new ArrayList<>();

        // Menu Principal
        lista.add(new MenuMenuItenTO("miprincipal", "/view/login.fxml",
                idioma.getProperty("menu.nombre.principal", "Principal"),
                idioma.getProperty("menuitem.nombre.salir", "Salir"), "Salir", "S"));

        // Menu Inventario
        lista.add(new MenuMenuItenTO("miproducto", "/view/main_producto.fxml",
                "Inventario", "Adm. Productos", "Gestión de Productos", "T"));

        // Menu Ventas
        lista.add(new MenuMenuItenTO("miventa", "/view/main_venta.fxml",
                "Ventas", "Reg. Venta", "Gestionar Ventas", "T"));

        // Menu Reportes
        lista.add(new MenuMenuItenTO("mireporte", "/view/main_reporte.fxml",
                "Reportes", "Rep. Ventas", "Reporte de Ventas", "T"));

        List<MenuMenuItenTO> accesoReal = new ArrayList<>();
        accesoReal.add(lista.get(0)); // Salir siempre visible

        switch (perfil) {
            case "Administrador":
                accesoReal.add(lista.get(4)); // Reg. Cliente
                accesoReal.add(lista.get(5)); // Reg. Venta
                break;
            case "Root":
                accesoReal = lista; // Acceso total
                break;
            case "Reporte":
                accesoReal.add(lista.get(1)); // Productos
                accesoReal.add(lista.get(6)); // Reportes
                break;
            default:
                // Perfil no reconocido: solo salir
                break;
        }
        return accesoReal;
    }

    @Override
    public Map<String, String[]> accesosAutorizados(List<MenuMenuItenTO> accesos) {
        Map<String, String[]> menuConfig = new HashMap<>();
        for (MenuMenuItenTO menu : accesos) {
            menuConfig.put("mi" + menu.getIdNombreObj(),
                    new String[]{menu.getRutaFile(), menu.getNombreTab(), menu.getTipoTab()});
        }
        return menuConfig;
    }
}
