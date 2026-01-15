package darwin.presenter;

import darwin.model.IConfigRepository;
import darwin.model.PresetRegistry;
import darwin.model.PropertiesConfigRepository;
import darwin.model.ValidationException;
import darwin.world.SimulationConfig;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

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
    @FXML private TextField dailyPlantsGrowField; // <--- NOWE POLE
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

    // Delegacja tworzenia okien do osobnej klasy (Refaktoryzacja)
    private final SimulationWindowManager windowManager = new SimulationWindowManager();

    @FXML
    public void initialize() {
        setupPresets();
    }

    private void setupPresets() {
        if (presetComboBox != null) {
            presetComboBox.getItems().addAll(presetRegistry.getAvailablePresets().keySet());

            presetComboBox.setOnAction(event -> {
                String selectedPreset = presetComboBox.getValue();
                if (selectedPreset != null) {
                    SimulationConfig config = presetRegistry.getAvailablePresets().get(selectedPreset);
                    fillFormWithConfig(config);
                }
            });
        }
    }

    @FXML
    private void onStartClicked() {
        try {
            SimulationConfig config = getConfigFromForm();

            windowManager.createAndShowSimulation(config);

            closeMenu();

        } catch (NumberFormatException e){
            showError("Błąd formatu", "Wpisz poprawne liczby całkowite!");
        } catch (ValidationException e) {
            showError("Błąd danych", e.getMessage());
        } catch (IOException e) {
            e.printStackTrace();
            showError("Błąd IO", "Nie można uruchomić symulacji: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            showError("Błąd krytyczny", "Nieoczekiwany błąd: " + e.getMessage());
        }
    }

    @FXML
    private void onSaveConfigClicked() {
        try {
            SimulationConfig config = getConfigFromForm();
            File file = showFileChooser("Zapisz konfigurację", true);

            if (file != null) {
                configRepository.save(config, file);
                showInfo("Sukces", "Zapisano konfigurację do pliku.");
            }
        } catch (ValidationException | NumberFormatException e) {
            showError("Błąd danych", "Popraw formularz przed zapisem:\n" + e.getMessage());
        } catch (IOException e) {
            showError("Błąd zapisu", "Nie udało się zapisać pliku: " + e.getMessage());
        }
    }

    @FXML
    private void onLoadConfigClicked() {
        try {
            File file = showFileChooser("Wczytaj konfigurację", false);

            if (file != null) {
                SimulationConfig config = configRepository.load(file);
                fillFormWithConfig(config);

                if(presetComboBox != null) presetComboBox.getSelectionModel().clearSelection();
                showInfo("Sukces", "Wczytano konfigurację.");
            }
        } catch (IOException e) {
            showError("Błąd odczytu", "Nie udało się wczytać pliku: " + e.getMessage());
        } catch (ValidationException e) {
            showError("Błąd danych", "Plik zawiera błędne dane: " + e.getMessage());
        }
    }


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
                .dailyPlantsGrow(parse(dailyPlantsGrowField)) // <--- DODANO NOWE POLE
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

    private void fillFormWithConfig(SimulationConfig config) {
        widthField.setText(String.valueOf(config.width()));
        heightField.setText(String.valueOf(config.height()));
        startEnergyField.setText(String.valueOf(config.startEnergy()));
        moveEnergyField.setText(String.valueOf(config.moveEnergy()));
        plantEnergyField.setText(String.valueOf(config.plantEnergy()));
        jungleRatioField.setText(String.valueOf(config.jungleRatio()));
        initialAnimalsField.setText(String.valueOf(config.initialAnimals()));
        initialPlantsField.setText(String.valueOf(config.initialPlants()));
        dailyPlantsGrowField.setText(String.valueOf(config.dailyPlantsGrow())); // <--- DODANO NOWE POLE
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

    private void closeMenu() {
        Stage stage = (Stage) widthField.getScene().getWindow();
        stage.close();
    }

    private File showFileChooser(String title, boolean saveMode) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle(title);
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Konfiguracja Darwin (*.properties)", "*.properties"));
        Stage stage = (Stage) widthField.getScene().getWindow();
        return saveMode ? fileChooser.showSaveDialog(stage) : fileChooser.showOpenDialog(stage);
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