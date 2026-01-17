package darwin.presenter;

import darwin.model.Animal;
import darwin.model.Vector2d;
import darwin.world.DarwinMap;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.List;

public class MapRenderer {
    private final Canvas canvas;

    // Stałe kolory - łatwo zmienić w jednym miejscu
    private static final Color BACK_COLOR = Color.rgb(43, 43, 43);
    private static final Color STEPPE_COLOR = Color.web("#ece6d8");
    private static final Color JUNGLE_COLOR = Color.web("#c1d6b8");
    private static final Color PLANT_COLOR = Color.web("#2e7d32");

    public MapRenderer(Canvas canvas) {
        this.canvas = canvas;
    }

    public void draw(DarwinMap map) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        double width = canvas.getWidth();
        double height = canvas.getHeight();

        double cellSize = calculateCellSize(map, width, height);
        // ZMIANA: map.getWidth() zamiast map.getConfig().width()
        double offsetX = (width - (cellSize * map.getWidth())) / 2.0;
        double offsetY = (height - (cellSize * map.getHeight())) / 2.0;

        drawBackground(gc, map, width, height, offsetX, offsetY, cellSize);

        synchronized (map) {
            drawPlants(gc, map, offsetX, offsetY, cellSize);
            drawAnimals(gc, map, offsetX, offsetY, cellSize);
        }
    }

    private double calculateCellSize(DarwinMap map, double w, double h) {
        // ZMIANA: Użycie metod delegujących (Demeter)
        double cellW = w / map.getWidth();
        double cellH = h / map.getHeight();
        return Math.min(cellW, cellH);
    }

    private void drawBackground(GraphicsContext gc, DarwinMap map, double w, double h, double offX, double offY, double size) {
        // Tło Canvasa
        gc.setFill(BACK_COLOR);
        gc.fillRect(0, 0, w, h);

        // ZMIANA: Użycie metod delegujących (Demeter)
        // Step
        gc.setFill(STEPPE_COLOR);
        gc.fillRect(offX, offY, map.getWidth() * size, map.getHeight() * size);

        // Dżungla
        double jungleH = map.getHeight() * map.getJungleRatio() / 100.0;
        double jungleY = offY + ((map.getHeight() - jungleH) / 2.0) * size;

        gc.setFill(JUNGLE_COLOR);
        gc.fillRect(offX, jungleY, map.getWidth() * size, jungleH * size);
    }

    private void drawPlants(GraphicsContext gc, DarwinMap map, double offX, double offY, double size) {
        gc.setFill(PLANT_COLOR);
        for (Vector2d pos : map.getGrasses().keySet()) {
            // Rysujemy z marginesem (+1 px) dla efektu
            gc.fillRect(offX + pos.getX() * size + 1, offY + pos.getY() * size + 1, size - 2, size - 2);
        }
    }

    private void drawAnimals(GraphicsContext gc, DarwinMap map, double offX, double offY, double size) {
        for (List<Animal> animals : map.getAnimals().values()) {
            if (animals == null || animals.isEmpty()) continue;

            // Wybieramy najsilniejszego do narysowania
            Animal animal = java.util.Collections.max(animals);

            // ZMIANA: map.getStartEnergy() zamiast map.getConfig().startEnergy()
            gc.setFill(calculateAnimalColor(animal, map.getStartEnergy()));

            gc.fillOval(offX + animal.getPosition().getX() * size,
                    offY + animal.getPosition().getY() * size,
                    size, size);
        }
    }

    private Color calculateAnimalColor(Animal animal, int startEnergy) {
        // Gradient od jasnego różu (słaby) do ciemnej czerwieni (silny)
        double energyRatio = Math.min(1.0, Math.max(0.0, (double) animal.getEnergy() / startEnergy));
        return Color.web("#ffcdd2").interpolate(Color.web("#b71c1c"), energyRatio);
    }
}