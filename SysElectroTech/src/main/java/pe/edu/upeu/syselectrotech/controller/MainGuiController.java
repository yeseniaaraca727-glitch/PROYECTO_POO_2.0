package pe.edu.upeu.syselectrotech.controller;

import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import pe.edu.upeu.syselectrotech.config.AppContext;
import pe.edu.upeu.syselectrotech.dto.SessionManager;
import pe.edu.upeu.syselectrotech.service.IMenuMenuItemDao;

import java.io.IOException;

public class MainGuiController {

    @FXML TabPane  tabPaneFx;
    @FXML BorderPane mainRoot;
    @FXML Label    lblModulo;
    @FXML Label    lblUsuarioTop;
    @FXML Label    lblPerfilTop;
    @FXML Button   btnModo;
    @FXML Button   btnNotif;
    @FXML Label    badgeNotif;
    @FXML VBox     panelNotif;
    @FXML VBox     listaNotif;

    // Sidebar buttons
    @FXML Button btnDashboard;
    @FXML Button btnProductos;
    @FXML Button btnCategorias;
    @FXML Button btnMarcas;
    @FXML Button btnProveedores;
    @FXML Button btnClientes;
    @FXML Button btnVentas;
    @FXML Button btnCompras;
    @FXML Button btnReportes;
    @FXML Button btnConfig;

    private final IMenuMenuItemDao menuDao;
    private boolean modoOscuro = false;
    private Button btnActivo = null;

    public MainGuiController(IMenuMenuItemDao menuDao) {
        this.menuDao = menuDao;
    }

    @FXML
    public void initialize() {
        // Info usuario en topbar
        lblUsuarioTop.setText(SessionManager.getInstance().getUserName());
        lblPerfilTop.setText(SessionManager.getInstance().getUserPerfil());

        // Cargar notificaciones de muestra
        cargarNotificaciones();

        // Abrir Dashboard por defecto
        Platform.runLater(() -> abrirVista("/view/dashboard.fxml", "Dashboard", btnDashboard));
    }

    /* =================== NAVEGACIÓN SIDEBAR =================== */

    @FXML void navDashboard(ActionEvent e)
    { abrirVista("/view/dashboard.fxml",  "Dashboard", btnDashboard); }
    @FXML void navProductos(ActionEvent e)
    { abrirVista("/view/main_producto.fxml","Productos",        btnProductos); }
    @FXML void navClientes(ActionEvent e)
    { abrirVista("/view/main_cliente.fxml","Clientes",          btnClientes); }
    @FXML void navVentas(ActionEvent e)
    { abrirVista("/view/main_venta.fxml",  "Ventas",            btnVentas); }
    @FXML void navReportes(ActionEvent e)
    { abrirVista("/view/main_reporte.fxml","Reportes",          btnReportes); }


    private void abrirVista(String fxmlPath, String titulo, Button btnNav) {
        // Marcar botón activo en sidebar
        if (btnActivo != null) {
            btnActivo.getStyleClass().remove("sidebar-btn-active");
            if (!btnActivo.getStyleClass().contains("sidebar-btn"))
                btnActivo.getStyleClass().add("sidebar-btn");
        }
        btnActivo = btnNav;
        if (btnNav != null && !btnNav.getStyleClass().contains("sidebar-btn-active"))
            btnNav.getStyleClass().add("sidebar-btn-active");

        lblModulo.setText(titulo);

        try {
            AppContext ctx = AppContext.getInstance();
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            loader.setControllerFactory(ctx::getBean);
            Parent root = loader.load();

            ScrollPane sp = new ScrollPane(root);
            sp.setFitToWidth(true); sp.setFitToHeight(true);
            sp.getStyleClass().add("content-scroll");

            Tab tab = new Tab(titulo, sp);
            tab.setClosable(true);

            // Fade al cambiar
            FadeTransition ft = new FadeTransition(Duration.millis(220), root);
            ft.setFromValue(0); ft.setToValue(1); ft.play();

            tabPaneFx.getTabs().clear();
            tabPaneFx.getTabs().add(tab);
            tabPaneFx.getSelectionModel().selectLast();

        } catch (Exception ex) {
            // Vista no implementada aún: mostrar placeholder
            mostrarPlaceholder(titulo);
        }
    }

    private void mostrarPlaceholder(String titulo) {
        VBox ph = new VBox(16);
        ph.setAlignment(javafx.geometry.Pos.CENTER);
        ph.setStyle("-fx-background-color:#F1F5F9;");
        Label ico = new Label("🚧");
        ico.setStyle("-fx-font-size:52px;");
        Label msg = new Label("Módulo «" + titulo + "» en construcción");
        msg.setStyle("-fx-font-size:18px; -fx-text-fill:#64748B; -fx-font-weight:bold;");
        Label sub = new Label("Esta vista estará disponible próximamente.");
        sub.setStyle("-fx-font-size:13px; -fx-text-fill:#94A3B8;");
        ph.getChildren().addAll(ico, msg, sub);

        Tab tab = new Tab(titulo, ph);
        tab.setClosable(true);
        tabPaneFx.getTabs().clear();
        tabPaneFx.getTabs().add(tab);
    }

    /* =================== MODO OSCURO =================== */

    @FXML
    private void toggleModo(ActionEvent e) {
        modoOscuro = !modoOscuro;
        Scene scene = mainRoot.getScene();
        if (modoOscuro) {
            mainRoot.getStyleClass().add("dark-mode");
            scene.getStylesheets().clear();
            scene.getStylesheets().add(getClass().getResource("/css/erp-theme.css").toExternalForm());
            btnModo.setText("☀ Modo Claro");
        } else {
            mainRoot.getStyleClass().remove("dark-mode");
            scene.getStylesheets().clear();
            scene.getStylesheets().add(getClass().getResource("/css/erp-theme.css").toExternalForm());
            btnModo.setText("🌙 Modo Oscuro");
        }
    }

    /* =================== NOTIFICACIONES =================== */

    @FXML
    private void toggleNotificaciones(ActionEvent e) {
        boolean visible = panelNotif.isVisible();
        panelNotif.setVisible(!visible);
        panelNotif.setManaged(!visible);
    }

    private void cargarNotificaciones() {
        listaNotif.getChildren().clear();
        agregarNotif("⚠", "Stock crítico: Laptop HP Pavilion — 2 unid.", "Hace 5 min",  "#EF4444");
        agregarNotif("⚠", "Stock crítico: Cable HDMI — 1 unid.",          "Hace 12 min", "#EF4444");
        agregarNotif("ℹ", "Nueva venta registrada por admin",              "Hace 30 min", "#2563EB");
    }

    private void agregarNotif(String icono, String texto, String tiempo, String color) {
        HBox item = new HBox(10);
        item.getStyleClass().add("notif-item");
        item.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        Label dot = new Label(icono);
        dot.setStyle("-fx-font-size:16px;");

        VBox content = new VBox(2);
        Label txt = new Label(texto);
        txt.getStyleClass().add("notif-text");
        txt.setWrapText(true); txt.setMaxWidth(220);
        Label tl = new Label(tiempo);
        tl.getStyleClass().add("notif-time");
        content.getChildren().addAll(txt, tl);
        item.getChildren().addAll(dot, content);
        listaNotif.getChildren().add(item);
    }

    /* =================== CERRAR SESIÓN =================== */

    @FXML
    private void cerrarSesion(ActionEvent e) {
        try {
            AppContext ctx = AppContext.getInstance();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/login.fxml"));
            loader.setControllerFactory(ctx::getBean);
            Parent loginRoot = loader.load();

            Stage stage = (Stage) mainRoot.getScene().getWindow();
            Scene scene = new Scene(loginRoot);
            stage.setScene(scene);
            stage.setTitle("SysElectroTech — Iniciar Sesión");
            stage.setResizable(false);
            stage.setWidth(880); stage.setHeight(540);
            stage.centerOnScreen();
            stage.show();
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}
