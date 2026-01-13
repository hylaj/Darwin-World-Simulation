package darwin.presenter;

import darwin.world.CsvStatisticsWriter;
import darwin.world.DarwinMap;
import darwin.world.SimulationConfig;
import darwin.world.SimulationEngine;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.io.IOException;

public class StartMenuPresenter {
    @FXML
    private TextField widthField;
    @FXML private TextField heightField;
    @FXML private TextField initialAnimalsField;
    @FXML private CheckBox isFomoVariantCheckbox;

    @FXML
    private void onStartClicked() throws IOException {
        try {

            int width = Integer.parseInt(widthField.getText());
            int height = Integer.parseInt(heightField.getText());
            int initialAnimals = Integer.parseInt(initialAnimalsField.getText());
            boolean isFomoVariant = isFomoVariantCheckbox.isSelected();

            SimulationConfig config = new SimulationConfig(
                    width,
                    height,
                    30,
                    2,
                    10,
                    20,
                    initialAnimals,
                    200,
                    50,
                    10,
                    0,
                    5,
                    4,
                    isFomoVariant,
                    5,
                    5,
                    10
            );

            startSimulationWindow(config);

            Stage menuStage = (Stage) widthField.getScene().getWindow();
            menuStage.close();
        } catch (NumberFormatException e){
            System.out.println("Błąd: Wpisz poprawne liczby!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void startSimulationWindow(SimulationConfig config) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getClassLoader().getResource("simulation.fxml"));
        BorderPane view = loader.load();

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

        // Tworzymy nowe okno (Stage) dla symulacji + wyświetlenie okna
        Stage simulationStage = new Stage();
        Scene scene = new Scene(view);
        simulationStage.setScene(scene);
        simulationStage.setTitle("Darwin World");

        // Zatrzymanie silnika przy zamknięciu okna
        simulationStage.setOnCloseRequest(e -> {
            engine.stop();
            System.exit(0);
        });

        simulationStage.show();

    }

}
