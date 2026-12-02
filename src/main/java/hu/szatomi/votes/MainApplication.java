package hu.szatomi.votes;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MainApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(MainApplication.class.getResource("votes-view.fxml"));
        stage.setScene(new Scene(loader.load(), 1150, 650));
        stage.setTitle("Votes");
        stage.show();
    }
}
