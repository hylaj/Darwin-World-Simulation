package darwin.presenter;

import darwin.world.CsvStatisticsWriter;
import darwin.world.DarwinMap;
import darwin.world.SimulationConfig;
import darwin.world.SimulationEngine;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.io.IOException;

public class SimulationWindowManager {
    private static int simulationIdCounter = 1;

    public void createAndShowSimulation(SimulationConfig config) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getClassLoader().getResource("simulation.fxml"));
        BorderPane view = loader.load();

        // 1. Inicjalizacja Modelu (Mapa + Silnik)
        DarwinMap map = new DarwinMap(config);
        SimulationEngine engine = new SimulationEngine(map);

        // 2. Dodanie zapisu statystyk do pliku
        int currentId = simulationIdCounter++;
        map.addObserver(new CsvStatisticsWriter(currentId));

        // 3. Konfiguracja Prezentera (Wstrzyknięcie zależności)
        SimulationPresenter presenter = loader.getController();
        presenter.init(map, engine);

        // 4. Uruchomienie Silnika w tle
        Thread simulationThread = new Thread(engine);
        simulationThread.start();

        // 5. Konfiguracja i pokazanie Okna
        Stage stage = new Stage();
        stage.setScene(new Scene(view));
        stage.setTitle("Darwin World - Symulacja #" + currentId);

        // Zatrzymanie wątku silnika po zamknięciu okna "X"
        stage.setOnCloseRequest(e -> engine.stop());

        stage.show();
    }
}