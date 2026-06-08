package pe.edu.upeu.syselectrotech.controller;

import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;

public class SplashController {

    @FXML private ProgressBar progressBar;
    @FXML private Label lblEstado;
    @FXML private StackPane splashRoot;

    private Stage stage;

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    @FXML
    public void initialize() {
        // Fade in del splash
        FadeTransition fadeIn = new FadeTransition(Duration.millis(600), splashRoot);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();

        // Animación de barra de progreso con mensajes
        String[] mensajes = {
            "Iniciando SysElectroTech...",
            "Conectando a la base de datos...",
            "Cargando módulos del sistema...",
            "Preparando interfaz ERP...",
            "¡Listo!"
        };

        Timeline timeline = new Timeline();
        for (int i = 0; i <= 100; i++) {
            final double prog = i / 100.0;
            final int idx = Math.min((int)(prog * mensajes.length), mensajes.length - 1);
            timeline.getKeyFrames().add(new KeyFrame(Duration.millis(20 * i),
                new KeyValue(progressBar.progressProperty(), prog)));
            if (i % 20 == 0) {
                final int fi = idx;
                final double fp = prog;
                timeline.getKeyFrames().add(new KeyFrame(Duration.millis(20 * i),
                    e -> lblEstado.setText(mensajes[fi])));
            }
        }
        timeline.setOnFinished(e -> abrirLogin());
        timeline.play();
    }

    private void abrirLogin() {
        try {
            Thread.sleep(300);
        } catch (InterruptedException ignored) {}
        Platform.runLater(() -> {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/login.fxml"));
                // El controlador ya fue registrado en AppContext
                pe.edu.upeu.syselectrotech.config.AppContext ctx =
                    pe.edu.upeu.syselectrotech.config.AppContext.getInstance();
                loader.setControllerFactory(ctx::getBean);
                Parent loginRoot = loader.load();

                FadeTransition fadeOut = new FadeTransition(Duration.millis(400), splashRoot);
                fadeOut.setFromValue(1);
                fadeOut.setToValue(0);
                fadeOut.setOnFinished(ev -> {
                    Scene loginScene = new Scene(loginRoot);
                    stage.setScene(loginScene);
                    stage.setTitle("SysElectroTech — Iniciar Sesión");
                    stage.setResizable(false);
                    stage.centerOnScreen();
                    stage.show();
                });
                fadeOut.play();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
    }
}
