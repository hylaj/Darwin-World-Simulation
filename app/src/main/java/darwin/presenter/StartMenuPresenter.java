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
    @FXML private TextField widthField;
    @FXML private TextField heightField;
    @FXML private TextField startEnergyField;
    @FXML private TextField moveEnergyField;
    @FXML private TextField plantEnergyField;
    @FXML private TextField jungleRatioField;
    @FXML private TextField initialAnimalsField;
    @FXML private TextField initialPlantsField;
    @FXML private TextField reproductionEnergyField;
    @FXML private TextField reproductionCostField;
    @FXML private TextField minMutationsField;
    @FXML private TextField maxMutationsField;
    @FXML private TextField genomeLengthField;

    @FXML private CheckBox isFomoVariantCheckbox;

    @FXML private TextField fomoRadiusField;
    @FXML private TextField fomoThresholdField;
    @FXML private TextField fomoMaxDistanceField;

    @FXML
    private void onStartClicked() throws IOException {
        try {
            int width = Integer.parseInt(widthField.getText());
            int height = Integer.parseInt(heightField.getText());
            int startEnergy = Integer.parseInt(startEnergyField.getText());
            int moveEnergy = Integer.parseInt(moveEnergyField.getText());
            int plantEnergy = Integer.parseInt(plantEnergyField.getText());
            int jungleRatio = Integer.parseInt(jungleRatioField.getText());
            int initialAnimals = Integer.parseInt(initialAnimalsField.getText());
            int initialPlants = Integer.parseInt(initialPlantsField.getText());
            int reproductionEnergy = Integer.parseInt(reproductionEnergyField.getText());
            int reproductionCost = Integer.parseInt(reproductionCostField.getText());
            int minMutations = Integer.parseInt(minMutationsField.getText());
            int maxMutations = Integer.parseInt(maxMutationsField.getText());
            int genomeLength = Integer.parseInt(genomeLengthField.getText());

            boolean isFomoVariant = isFomoVariantCheckbox.isSelected();

            int fomoRadius = Integer.parseInt(fomoRadiusField.getText());
            int fomoThreshold = Integer.parseInt(fomoThresholdField.getText());
            int fomoMaxDistance = Integer.parseInt(fomoMaxDistanceField.getText());

            SimulationConfig config = new SimulationConfig(
                    width,
                    height,
                    startEnergy,
                    moveEnergy,
                    plantEnergy,
                    jungleRatio,
                    initialAnimals,
                    initialPlants,
                    reproductionEnergy,
                    reproductionCost,
                    minMutations,
                    maxMutations,
                    genomeLength,
                    isFomoVariant,
                    fomoRadius,
                    fomoThreshold,
                    fomoMaxDistance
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
