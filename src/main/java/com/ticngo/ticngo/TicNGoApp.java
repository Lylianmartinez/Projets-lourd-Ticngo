package com.ticngo.ticngo;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

public class TicNGoApp extends Application {

    public static ConfigurableApplicationContext springContext;
    public static Stage primaryStage;

    @Override
    public void init() {
        setSpringContext(new SpringApplicationBuilder(TicngoApplication.class)
                .run(getParameters().getRaw().toArray(new String[0])));
    }

    @Override
    public void start(Stage stage) throws Exception {
        setPrimaryStage(stage);
        navigateTo("/fxml/login.fxml", "Tic'n Go — Connexion", 460, 420, false);
        primaryStage.show();
    }

    private static void setSpringContext(ConfigurableApplicationContext context) {
        springContext = context;
    }

    private static void setPrimaryStage(Stage stage) {
        primaryStage = stage;
    }

    @Override
    public void stop() {
        springContext.close();
        Platform.exit();
    }

    /** Charge un FXML et remplace la scène courante. */
    public static void navigateTo(String fxmlPath, String title,
                                   double width, double height,
                                   boolean maximized) throws Exception {
        FXMLLoader loader = new FXMLLoader(TicNGoApp.class.getResource(fxmlPath));
        loader.setControllerFactory(springContext::getBean);
        Scene scene = new Scene(loader.load(), width, height);
        primaryStage.setTitle(title);
        primaryStage.setScene(scene);
        primaryStage.setMaximized(maximized);
        primaryStage.setResizable(maximized);
        primaryStage.centerOnScreen();
    }
}
