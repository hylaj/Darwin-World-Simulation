package darwin.presenter;

import darwin.model.IConfigRepository;
import darwin.model.PresetRegistry;
import darwin.model.PropertiesConfigRepository;
import darwin.model.ValidationException;
import darwin.world.CsvStatisticsWriter;
import darwin.world.DarwinMap;
import darwin.world.SimulationConfig;
import darwin.world.SimulationEngine;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import javafx.stage.FileChooser;
import java.io.File;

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

    @FXML private ComboBox<String> presetComboBox;
    private final IConfigRepository configRepository = new PropertiesConfigRepository();
    private final PresetRegistry presetRegistry = new PresetRegistry();
  
    private static int simulationId = 1;

    @FXML
    public void initialize() {
        setupPresets();
    }

    private void setupPresets() {
        // Wypełniamy ComboBox nazwami presetów
        presetComboBox.getItems().addAll(presetRegistry.getAvailablePresets().keySet());

        // Nasłuchujemy na zmianę wyboru
        presetComboBox.setOnAction(event -> {
            String selectedPreset = presetComboBox.getValue();
            if (selectedPreset != null) {
                SimulationConfig config = presetRegistry.getAvailablePresets().get(selectedPreset);
                fillFormWithConfig(config);
            }
        });
    }
    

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

    @FXML
    private void onSaveConfigClicked() {
        try {
            SimulationConfig config = getConfigFromForm();

            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Zapisz konfigurację");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Konfiguracja Darwin (*.properties)", "*.properties"));

            File file = fileChooser.showSaveDialog(widthField.getScene().getWindow());

            if (file != null) {
                configRepository.save(config, file);
                showInfo("Sukces", "Zapisano konfigurację do pliku.");
            }
        } catch (ValidationException | NumberFormatException e) {
            showError("Błąd danych", "Popraw błędy w formularzu przed zapisem:\n" + e.getMessage());
        } catch (IOException e) {
            showError("Błąd zapisu", "Nie udało się zapisać pliku: " + e.getMessage());
        }
    }


    @FXML
    private void onLoadConfigClicked() {
        try {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Wczytaj konfigurację");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Konfiguracja Darwin (*.properties)", "*.properties"));

            File file = fileChooser.showOpenDialog(widthField.getScene().getWindow());

            if (file != null) {
                SimulationConfig config = configRepository.load(file);
                fillFormWithConfig(config); // Wypełniamy formularz danymi z pliku
                presetComboBox.getSelectionModel().clearSelection(); // Resetujemy wybór presetu
                showInfo("Sukces", "Wczytano konfigurację.");
            }
        } catch (IOException e) {
            showError("Błąd odczytu", "Nie udało się wczytać pliku: " + e.getMessage());
        } catch (ValidationException e) {
            showError("Błąd danych", "Plik zawiera niepoprawne dane: " + e.getMessage());
        }
    }



    // Wyciąganie danych z widoku do modelu
    private SimulationConfig getConfigFromForm() {
        return SimulationConfig.builder()
                .width(parse(widthField))
                .height(parse(heightField))
                .startEnergy(parse(startEnergyField))
                .moveEnergy(parse(moveEnergyField))
                .plantEnergy(parse(plantEnergyField))
                .jungleRatio(parse(jungleRatioField))
                .initialAnimals(parse(initialAnimalsField))
                .initialPlants(parse(initialPlantsField))
                .reproductionEnergy(parse(reproductionEnergyField))
                .reproductionCost(parse(reproductionCostField))
                .minMutations(parse(minMutationsField))
                .maxMutations(parse(maxMutationsField))
                .genomeLength(parse(genomeLengthField))
                .isFomoVariant(isFomoVariantCheckbox.isSelected())
                .fomoRadius(parse(fomoRadiusField))
                .fomoThreshold(parse(fomoThresholdField))
                .fomoMaxDistance(parse(fomoMaxDistanceField))
                .build();
    }

    //  Wpychanie danych z modelu do widoku
    private void fillFormWithConfig(SimulationConfig config) {
        widthField.setText(String.valueOf(config.width()));
        heightField.setText(String.valueOf(config.height()));
        startEnergyField.setText(String.valueOf(config.startEnergy()));
        moveEnergyField.setText(String.valueOf(config.moveEnergy()));
        plantEnergyField.setText(String.valueOf(config.plantEnergy()));
        jungleRatioField.setText(String.valueOf(config.jungleRatio()));
        initialAnimalsField.setText(String.valueOf(config.initialAnimals()));
        initialPlantsField.setText(String.valueOf(config.initialPlants()));
        reproductionEnergyField.setText(String.valueOf(config.reproductionEnergy()));
        reproductionCostField.setText(String.valueOf(config.reproductionCost()));
        minMutationsField.setText(String.valueOf(config.minMutations()));
        maxMutationsField.setText(String.valueOf(config.maxMutations()));
        genomeLengthField.setText(String.valueOf(config.genomeLength()));

        isFomoVariantCheckbox.setSelected(config.isFomoVariant());
        fomoRadiusField.setText(String.valueOf(config.fomoRadius()));
        fomoThresholdField.setText(String.valueOf(config.fomoThreshold()));
        fomoMaxDistanceField.setText(String.valueOf(config.fomoMaxDistance()));
    }


    private int parse(TextField field) {
        return Integer.parseInt(field.getText());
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

    private void showInfo(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }


}
