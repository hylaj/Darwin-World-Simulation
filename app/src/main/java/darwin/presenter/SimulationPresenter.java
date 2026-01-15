package darwin.presenter;

import darwin.model.Vector2d;
import darwin.world.DarwinMap;
import darwin.world.IMapObserver;
import darwin.world.SimulationEngine;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;

public class SimulationPresenter implements IMapObserver {

    @FXML private Canvas mapCanvas;
    @FXML private Button stopButton;
    @FXML private Label statAnimalCount;
    @FXML private Label statPlantCount;
    @FXML private Label statFreeFields;
    @FXML private Label statAvgEnergy;
    @FXML private Label statAvgLife;
    @FXML private Label statAvgChildren;
    @FXML private Label statGenotype;

    private DarwinMap map;
    private SimulationEngine engine;
    private MapRenderer renderer;

    private boolean isGameOver = false;
    private int dayCounter = 0;

    // Metoda inicjalizująca - wywoływana przez Managera
    public void init(DarwinMap map, SimulationEngine engine) {
        this.map = map;
        this.engine = engine;
        this.renderer = new MapRenderer(mapCanvas);
        this.map.addObserver(this);
    }

    @FXML
    public void initialize() {
        stopButton.setOnAction(event -> togglePause());
    }

    private void togglePause() {
        if (engine != null) {
            engine.onPauseClicked();
            stopButton.setText(engine.isPaused() ? "Wznów" : "Pauza");
        }
    }

    @Override
    public void mapChanged(DarwinMap map) {
        Platform.runLater(() -> {
            if (renderer != null) {
                renderer.draw(map);
            }
            updateStats();
            checkGameOver();
            dayCounter++;
        });
    }

    private void updateStats() {
        if (map == null) return;
        synchronized (map) {
            statAnimalCount.setText(String.valueOf(map.getAnimalCount()));
            statPlantCount.setText(String.valueOf(map.getGrassCount()));
            statFreeFields.setText(String.valueOf(map.getFreeFieldsCount()));
            statAvgEnergy.setText(String.format("%.2f", map.getAverageEnergy()));
            statAvgLife.setText(String.format("%.2f", map.getAverageLifeSpan()));
            statAvgChildren.setText(String.format("%.2f", map.getAverageChildrenCount()));
            statGenotype.setText(map.getMostPopularGenotype());
        }
    }

    private void checkGameOver() {
        if (!isGameOver && map.getAnimalCount() == 0) {
            isGameOver = true;
            showInfoAlert("Koniec Symulacji", "Wszystkie zwierzęta wyginęły.\nSymulacja trwała " + dayCounter + " dni.");
        }
    }

    @FXML
    private void onNewSimulationClicked() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getClassLoader().getResource("menu.fxml"));
            Parent view = loader.load();
            Stage menuStage = new Stage();
            menuStage.setTitle("Darwin World - Nowa Konfiguracja");
            menuStage.setScene(new Scene(view));
            menuStage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showInfoAlert(String header, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.show();
    }
}