package pe.edu.upeu.syselectrotech.controller;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.image.Image;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;
import pe.edu.upeu.syselectrotech.components.StageManager;
import pe.edu.upeu.syselectrotech.config.AppContext;
import pe.edu.upeu.syselectrotech.dto.SessionManager;
import pe.edu.upeu.syselectrotech.model.Usuario;
import pe.edu.upeu.syselectrotech.service.IUsuarioService;

import java.io.IOException;

public class LoginController {

    @FXML TextField   txtUsuario;
    @FXML PasswordField txtClave;
    @FXML Button      btnIngresar;
    @FXML CheckBox    chkRecordar;
    @FXML Label       lblError;
    @FXML HBox        loginRoot;

    private final IUsuarioService usuarioService;

    public LoginController(IUsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @FXML
    public void initialize() {
        // Fade in
        loginRoot.setOpacity(0);
        FadeTransition ft = new FadeTransition(Duration.millis(700), loginRoot);
        ft.setFromValue(0); ft.setToValue(1); ft.play();

        // Enter en clave dispara login
        txtClave.setOnAction(this::login);
        txtUsuario.setOnAction(e -> txtClave.requestFocus());
    }

    @FXML
    private void login(ActionEvent event) {
        String user = txtUsuario.getText().trim();
        String pass = txtClave.getText();
        lblError.setText("");

        if (user.isEmpty() || pass.isEmpty()) {
            shakeError("Usuario y contraseña son obligatorios.");
            return;
        }
        try {
            usuarioService.loginUsuario(user, pass)
                .ifPresentOrElse(
                    u -> abrirMain(event, u),
                    () -> shakeError("Credencial inválido. Intente nuevamente.")
                );
        } catch (Exception e) {
            shakeError("Error de conexión: " + e.getMessage());
        }
    }

    private void shakeError(String msg) {
        lblError.setText(msg);
        ScaleTransition st = new ScaleTransition(Duration.millis(80), btnIngresar);
        st.setFromX(1); st.setToX(1.03);
        st.setCycleCount(4); st.setAutoReverse(true);
        st.play();
    }

    private void abrirMain(ActionEvent event, Usuario usu) {
        SessionManager.getInstance().setUserId(usu.getIdUsuario());
        SessionManager.getInstance().setUserName(usu.getUsuario());
        SessionManager.getInstance().setUserPerfil(usu.getIdPerfil().getNombre());

        try {
            AppContext ctx = AppContext.getInstance();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/maingui.fxml"));
            loader.setControllerFactory(ctx::getBean);
            Parent root = loader.load();

            Screen screen = Screen.getPrimary();
            Rectangle2D bounds = screen.getBounds();
            Scene scene = new Scene(root, bounds.getWidth(), bounds.getHeight() - 30);
            scene.getStylesheets().add(getClass().getResource("/css/erp-theme.css").toExternalForm());

            Stage stage = (Stage)((Node) event.getSource()).getScene().getWindow();
            try {
                stage.getIcons().add(new Image(getClass().getResource("/img/store.png").toExternalForm()));
            } catch (Exception ignored) {}
            stage.setScene(scene);
            stage.setTitle("SysElectroTech — ERP de Ventas");
            stage.setX(bounds.getMinX()); stage.setY(bounds.getMinY());
            stage.setResizable(true);
            stage.setWidth(bounds.getWidth()); stage.setHeight(bounds.getHeight());
            StageManager.setPrimaryStage(stage);
            stage.show();
        } catch (IOException e) {
            shakeError("Error al cargar el sistema: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void cerrar(ActionEvent event) {
        Stage stage = (Stage)((Node) event.getSource()).getScene().getWindow();
        stage.close(); Platform.exit(); System.exit(0);
    }
}
