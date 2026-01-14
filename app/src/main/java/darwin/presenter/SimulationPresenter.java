package darwin.presenter;

import darwin.model.Animal;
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
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

public class SimulationPresenter implements IMapObserver {

    @FXML
    private Canvas mapCanvas;
    @FXML
    private Button stopButton;

    // Labelki
    @FXML
    private Label statAnimalCount;
    @FXML
    private Label statPlantCount;
    @FXML
    private Label statFreeFields;
    @FXML
    private Label statAvgEnergy;
    @FXML
    private Label statAvgLife;
    @FXML
    private Label statAvgChildren;
    @FXML
    private Label statGenotype;

    private DarwinMap map;
    private SimulationEngine engine;
    private boolean isGameOver = false;
    private int dayCounter = 0;

    public void setWorldMap(DarwinMap map) {
        this.map = map;
        this.isGameOver = false;
        this.dayCounter = 0;
        map.addObserver(this);
    }

    public void setEngine(SimulationEngine engine) {
        this.engine = engine;
    }

    @FXML
    public void initialize() {
        stopButton.setOnAction(event -> {
            if (engine != null) {
                engine.onPauseClicked();
                stopButton.setText(engine.isPaused() ? "Wznów" : "Pauza");
            }
        });
    }

    @Override
    public void mapChanged(DarwinMap map) {
        Platform.runLater(() -> {
            drawMap();
            updateStats();
            dayCounter++;
            
            if (map.getAnimalCount() == 0 && !isGameOver) {
                isGameOver = true;
                showGameOverAlert();
            }
        });
    }

    private void updateStats() {
        if (map == null) return;
        synchronized (map) {
            statAnimalCount.setText(String.valueOf(map.getAnimalCount()));
            statPlantCount.setText(String.valueOf(map.getGrassCount()));
            statFreeFields.setText(String.valueOf(map.getFreeFieldsCount()));
            statAvgEnergy.setText(String.format("%.2f", map.getAverageEnergy())); // TU BYŁ BŁĄD
            statAvgLife.setText(String.format("%.2f", map.getAverageLifeSpan())); // To akurat jest bezpieczne (osobna klasa Stats)
            statAvgChildren.setText(String.format("%.2f", map.getAverageChildrenCount()));
            statGenotype.setText(map.getMostPopularGenotype());
        }
    }

    private void drawMap() {
        GraphicsContext gc = mapCanvas.getGraphicsContext2D();

        double canvasW = mapCanvas.getWidth();
        double canvasH = mapCanvas.getHeight();

        // wymiar pojedynczego pola (zawsze kwadrat)
        double possibleCellW = canvasW / map.getConfig().width();
        double possibleCellH = canvasH / map.getConfig().height();
        double cellSize = Math.min(possibleCellW, possibleCellH);

        // przesunięcie żeby wyśrodkować mapę
        double mapDisplayWidth = cellSize * map.getConfig().width();
        double mapDisplayHeight = cellSize * map.getConfig().height();

        double offsetX = (canvasW - mapDisplayWidth) / 2.0;
        double offsetY = (canvasH - mapDisplayHeight) / 2.0;


        // Ramka (tło canvasa)
        gc.setFill(Color.rgb(43, 43, 43));
        gc.fillRect(0, 0, canvasW, canvasH);

        // step
        gc.setFill(Color.web("#ece6d8"));
        gc.fillRect(offsetX, offsetY, mapDisplayWidth, mapDisplayHeight);

        // dżungla
        double jungleHeight = map.getConfig().height() * map.getConfig().jungleRatio() / 100.0;
        double jungleLowerY = (map.getConfig().height() - jungleHeight) / 2.0;

        double junglePixelY = offsetY + (jungleLowerY * cellSize);
        double junglePixelH = jungleHeight * cellSize;

        gc.setFill(Color.web("#c1d6b8"));
        gc.fillRect(offsetX, junglePixelY, mapDisplayWidth, junglePixelH);


        synchronized (map) {
            // rośliny
            gc.setFill(Color.web("#2e7d32"));
            for (Vector2d pos : map.getGrasses().keySet()) {
                // Najpierw obliczamy pozycję idealną (x, y)
                double x = offsetX + pos.getX() * cellSize;
                double y = offsetY + pos.getY() * cellSize;

                // dodanie odstepu miedzy roslinami
                gc.fillRect(x + 1, y + 1, cellSize - 2, cellSize - 2);
            }

            // zwierzaki
            for (List<Animal> animals : map.getAnimals().values()) {
                if (!animals.isEmpty()) {
                    Animal animal = java.util.Collections.max(animals);
                    gc.setFill(getAnimalColor(animal));

                    double x = offsetX + animal.getPosition().getX() * cellSize;
                    double y = offsetY + animal.getPosition().getY() * cellSize;
                    
                    gc.fillOval(x, y, cellSize, cellSize);
                }
            }
        }
    }

    private Color getAnimalColor(Animal animal) {
        double startEnergy = map.getConfig().startEnergy();
        double currentEnergy = animal.getEnergy();

        // Obliczamy procent energii (maks 1.0, min 0.0)
        double energyRatio = Math.min(1.0, Math.max(0.0, currentEnergy / startEnergy));

        // DEFINICJA GRADIENTU:
        // 0% energii (umiera) -> Blady Czerwony/Różowy
        // 100% energii (zdrowy) -> Głęboki Bordowy/Brąz

        Color weak = Color.web("#ffcdd2"); // Jasny róż
        Color strong = Color.web("#b71c1c"); // Ciemna czerwień

        // Interpolacja koloru - płynne przejście
        return weak.interpolate(strong, energyRatio);
    }

    private void showGameOverAlert() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText("Koniec Symulacji");

        String message = String.format("Wszystkie zwierzęta wyginęły.\nSymulacja trwała %d dni.", dayCounter);
        alert.setContentText(message);

        alert.show();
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
}