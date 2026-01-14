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
import javafx.stage.Stage;

public class DarwinApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {

        FXMLLoader loader = new FXMLLoader(getClass().getClassLoader().getResource("simulation.fxml"));
        BorderPane view = loader.load();

        // Tymczasowo z palca później będzie z Menu

        SimulationConfig config = new SimulationConfig(
                100, 100,       // width, height
                100,           // startEnergy
                2,            // moveEnergy
                21,           // plantEnergy
                20,           // jungleRatio
                250,           // initialAnimals
                100,            // initialPlants
                50,           // reproductionEnergy
                10,           // reproductionCost
                0, 5, 4,
                false, 5, 5, 5
        );

        // inicjalizacja swiata
        DarwinMap map = new DarwinMap(config);
        SimulationEngine engine = new SimulationEngine(map);

        // zapis do csv
        map.addObserver(new CsvStatisticsWriter());

        // Konfiguracja prezentera
        SimulationPresenter presenter = loader.getController();
        presenter.setWorldMap(map);
        presenter.setEngine(engine);

        // Uruchomienie silnika w osobnym wątku
        Thread simulationThread = new Thread(engine);
        simulationThread.start();

        // wyświetlenie okna
        Scene scene = new Scene(view);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Darwin World");

        // Zatrzymanie silnika przy zamknięciu okna
        primaryStage.setOnCloseRequest(e -> {
            engine.stop();
            System.exit(0);
        });

        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}