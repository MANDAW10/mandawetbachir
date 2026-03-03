package isi.groupe1.chatisi;

import isi.groupe1.chatisi.service.UserService;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/isi/groupe1/chatisi/Login.fxml")
        );

        Scene scene = new Scene(loader.load());

        stage.setTitle("Messagerie ISI");
        stage.setMaximized(true);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        // Initialisation admin avant JavaFX
        UserService userService = new UserService();
        userService.createAdminIfNone();
        // Lancer l'application JavaFX
        launch(args);
    }
}
