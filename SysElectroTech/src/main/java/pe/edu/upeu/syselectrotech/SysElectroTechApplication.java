package pe.edu.upeu.syselectrotech;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import pe.edu.upeu.syselectrotech.config.AppContext;
import pe.edu.upeu.syselectrotech.config.DatabaseConfig;
import pe.edu.upeu.syselectrotech.controller.SplashController;

public class SysElectroTechApplication extends Application {

    @Override
    public void init() throws Exception {
        DatabaseConfig.init();
        System.out.println(">>> HikariCP + DDL inicializados");
        AppContext.getInstance();
        System.out.println(">>> AppContext listo");
    }

    @Override
    public void start(Stage stage) throws Exception {
        // Mostrar Splash Screen
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/splash.fxml"));
        StackPane splashRoot = loader.load();
        SplashController ctrl = loader.getController();
        ctrl.setStage(stage);

        Scene scene = new Scene(splashRoot);
        stage.setScene(scene);
        stage.setTitle("SysElectroTech");
        stage.setResizable(false);
        stage.centerOnScreen();
        stage.show();
    }

    @Override
    public void stop() throws Exception {
        DatabaseConfig.shutdown();
        super.stop();
    }
}
