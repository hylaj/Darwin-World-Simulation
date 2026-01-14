package darwin.presenter;

import darwin.model.ValidationException;
import darwin.world.CsvStatisticsWriter;
import darwin.world.DarwinMap;
import darwin.world.SimulationConfig;
import darwin.world.SimulationEngine;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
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

    private static int simulationId = 1;

    @FXML
    private void onStartClicked() {
        try {
            SimulationConfig config = SimulationConfig.builder()
                    .width(Integer.parseInt(widthField.getText()))
                    .height(Integer.parseInt(heightField.getText()))
                    .startEnergy(Integer.parseInt(startEnergyField.getText()))
                    .moveEnergy(Integer.parseInt(moveEnergyField.getText()))
                    .plantEnergy(Integer.parseInt(plantEnergyField.getText()))
                    .jungleRatio(Integer.parseInt(jungleRatioField.getText()))
                    .initialAnimals(Integer.parseInt(initialAnimalsField.getText()))
                    .initialPlants(Integer.parseInt(initialPlantsField.getText()))
                    .reproductionEnergy(Integer.parseInt(reproductionEnergyField.getText()))
                    .reproductionCost(Integer.parseInt(reproductionCostField.getText()))
                    .minMutations(Integer.parseInt(minMutationsField.getText()))
                    .maxMutations(Integer.parseInt(maxMutationsField.getText()))
                    .genomeLength(Integer.parseInt(genomeLengthField.getText()))
                    .isFomoVariant(isFomoVariantCheckbox.isSelected()) // Checkbox
                    .fomoRadius(Integer.parseInt(fomoRadiusField.getText()))
                    .fomoThreshold(Integer.parseInt(fomoThresholdField.getText()))
                    .fomoMaxDistance(Integer.parseInt(fomoMaxDistanceField.getText()))
                    .build();

            startSimulationWindow(config);

            Stage menuStage = (Stage) widthField.getScene().getWindow();

            // jesli chcemy miec mozliwosc uruchomienia kilku okien to nie mozemy zamykac menu
            menuStage.close();


        } catch (NumberFormatException e){
            showError("Błąd formatu", "Wpisz poprawne liczby!");

        } catch (ValidationException e) {
            showError("Błąd danych", e.getMessage());

        } catch (IOException e) {
            e.printStackTrace();
            showError("Błąd zapisu", "Nie można utworzyć pliku statystyk: " + e.getMessage());

        } catch (Exception e) {
            e.printStackTrace();
            showError("Błąd krytyczny", "Wystąpił nieoczekiwany błąd: " + e.getMessage());
        }
    }


    private void startSimulationWindow(SimulationConfig config) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getClassLoader().getResource("simulation.fxml"));
        BorderPane view = loader.load();

        // inicjalizacja swiata
        DarwinMap map = new DarwinMap(config);
        SimulationEngine engine = new SimulationEngine(map);

        // zapis do csv
        map.addObserver(new CsvStatisticsWriter(simulationId));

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

        simulationStage.setTitle("Darwin World - Symulacja #" + (simulationId++));
        // Zatrzymanie silnika przy zamknięciu okna
        simulationStage.setOnCloseRequest(e -> {
            engine.stop();
        });

        simulationStage.show();

    }

    private void showError(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
