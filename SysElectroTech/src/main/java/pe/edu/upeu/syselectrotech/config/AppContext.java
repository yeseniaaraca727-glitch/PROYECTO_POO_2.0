package pe.edu.upeu.syselectrotech.config;

import pe.edu.upeu.syselectrotech.controller.*;
import pe.edu.upeu.syselectrotech.repository.*;
import pe.edu.upeu.syselectrotech.service.IMenuMenuItemDao;
import pe.edu.upeu.syselectrotech.service.IUsuarioService;
import pe.edu.upeu.syselectrotech.service.impl.MenuMenuItemDaoImp;
import pe.edu.upeu.syselectrotech.service.impl.UsuarioServiceImp;
import pe.edu.upeu.syselectrotech.utils.ConsultaDNI;

import java.util.HashMap;
import java.util.Map;

public class AppContext {

    private static AppContext instance;

    public static synchronized AppContext getInstance() {
        if (instance == null) instance = new AppContext();
        return instance;
    }

    private final Map<Class<?>, Object> contenedor = new HashMap<>();

    private AppContext() {
        registrarRepositorios();
        registrarServicios();
        registrarControladores();
    }

    private void registrarRepositorios() {
        registrar(UsuarioRepository.class,      new UsuarioRepository());
        registrar(CategoriaRepository.class,    new CategoriaRepository());
        registrar(MarcaRepository.class,        new MarcaRepository());
        registrar(ProveedorRepository.class,    new ProveedorRepository());
        registrar(ClienteRepository.class,      new ClienteRepository());
        registrar(UnidadMedidaRepository.class, new UnidadMedidaRepository());
        registrar(ProductoRepository.class,     new ProductoRepository());
    }

    private void registrarServicios() {
        registrar(ConsultaDNI.class,      new ConsultaDNI());
        registrar(IMenuMenuItemDao.class, new MenuMenuItemDaoImp());
        registrar(IUsuarioService.class,  new UsuarioServiceImp(getBean(UsuarioRepository.class)));
    }

    private void registrarControladores() {
        registrar(LoginController.class,     new LoginController(getBean(IUsuarioService.class)));
        registrar(MainGuiController.class,   new MainGuiController(getBean(IMenuMenuItemDao.class)));
        registrar(DashboardController.class, new DashboardController());

        registrar(CategoriaController.class,
                new CategoriaController(getBean(CategoriaRepository.class)));
        registrar(MarcaController.class,
                new MarcaController(getBean(MarcaRepository.class)));
        registrar(ProveedorController.class,
                new ProveedorController(getBean(ProveedorRepository.class)));
        registrar(ClienteController.class,
                new ClienteController(getBean(ClienteRepository.class)));
        registrar(ProductoController.class,
                new ProductoController(
                        getBean(ProductoRepository.class),
                        getBean(CategoriaRepository.class),
                        getBean(MarcaRepository.class),
                        getBean(UnidadMedidaRepository.class)));
        registrar(VentaController.class, new VentaController());
        registrar(ReporteController.class, new ReporteController());
    }

    private void registrar(Class<?> tipo, Object bean) {
        contenedor.put(tipo, bean);
    }

    @SuppressWarnings("unchecked")
    public <T> T getBean(Class<T> tipo) {
        Object bean = contenedor.get(tipo);
        if (bean == null) {
            bean = contenedor.values().stream()
                    .filter(b -> tipo.isAssignableFrom(b.getClass()))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException(
                            "Bean no encontrado para: " + tipo.getName() +
                            "\n→ Regístralo en AppContext.registrarControladores()"));
        }
        return (T) bean;
    }
}
