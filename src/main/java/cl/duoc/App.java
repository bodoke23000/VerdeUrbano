package cl.duoc;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.fxml.FXMLLoader;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("view/main-view.fxml"));
        Scene scene = new Scene(loader.load());
        stage.setTitle("VerdeUrbano");
        stage.setScene(scene);
        stage.show();
    }
}
