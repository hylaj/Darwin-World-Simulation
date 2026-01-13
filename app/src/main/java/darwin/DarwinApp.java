package darwin;

import darwin.presenter.SimulationPresenter;
import darwin.world.CsvStatisticsWriter;
import darwin.world.DarwinMap;
import darwin.world.SimulationConfig;
import darwin.world.SimulationEngine;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class DarwinApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {

        FXMLLoader loader = new FXMLLoader(getClass().getClassLoader().getResource("menu.fxml"));
        VBox view = loader.load();

        Scene scene = new Scene(view);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Darwin World - Konfiguracja");
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}