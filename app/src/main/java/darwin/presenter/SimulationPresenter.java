package darwin.presenter;

import darwin.model.Animal;
import darwin.model.Vector2d;
import darwin.world.DarwinMap;
import darwin.world.IMapObserver;
import darwin.world.SimulationEngine;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;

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
    private boolean isGameOver = false; // <--- DODAJ TĘ LINIJKĘ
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
            // Twoje istniejące metody:
            drawMap();
            updateStats();
            dayCounter++; // Zwiększamy licznik dni

            // --- NOWY KOD: SPRAWDZANIE KONCA GRY ---
            if (map.getAnimalCount() == 0 && !isGameOver) {
                isGameOver = true; // Zapobiegamy ponownemu wyświetleniu
                showGameOverAlert();
            }
            // ---------------------------------------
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
        double cellW = canvasW / map.getConfig().width();
        double cellH = canvasH / map.getConfig().height();

        // tło - step
        gc.setFill(Color.web("#ece6d8"));
        gc.fillRect(0, 0, canvasW, canvasH);

        // tło - dzungla
        double jungleHeight = map.getConfig().height() * map.getConfig().jungleRatio() / 100.0;
        double jungleY = (map.getConfig().height() - jungleHeight) / 2.0;

        gc.setFill(Color.web("#c1d6b8"));
        gc.fillRect(0, jungleY * cellH, canvasW, jungleHeight * cellH);

        synchronized (map) {

            // rosliny
            gc.setFill(Color.web("#2e7d32"));
            for (Vector2d pos : map.getGrasses().keySet()) {
                gc.fillRect(pos.getX() * cellW + 1, pos.getY() * cellH + 1, cellW - 2, cellH - 2);
            }

            // zwierzaki
            for (List<Animal> animals : map.getAnimals().values()) {
                if (!animals.isEmpty()) {
                    Animal animal = java.util.Collections.max(animals);

                    gc.setFill(getAnimalColor(animal));
                    gc.fillOval(animal.getPosition().getX() * cellW, animal.getPosition().getY() * cellH, cellW, cellH);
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

}