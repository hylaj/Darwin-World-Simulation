package darwin.world;

import darwin.model.Grass;
import darwin.model.Vector2d;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class JungleGrassStrategy implements IGrassGrowthStrategy {
    private final Random random = new Random();

    @Override
    public void growGrass(DarwinMap map) {
        // ZMIANA: Używamy metody map.getDailyPlantsGrow() zamiast wyciągać config
        int plantsToGrow = map.getDailyPlantsGrow();

        if (plantsToGrow <= 0) return;

        for (int i = 0; i < plantsToGrow; i++) {
            plantOneGrass(map);
        }
    }

    // ZMIANA: Usunięto parametr config z metody
    private void plantOneGrass(DarwinMap map) {
        // ZMIANA: Używamy metod delegujących mapy
        int width = map.getWidth();
        int height = map.getHeight();

        // Wyliczamy równik
        int jungleHeight = (int) (height * map.getJungleRatio() / 100.0);
        int jungleLowerY = (height - jungleHeight) / 2;
        int jungleUpperY = jungleLowerY + jungleHeight;

        List<Vector2d> jungleFreeSpots = new ArrayList<>();
        List<Vector2d> steppeFreeSpots = new ArrayList<>();

        // Szukamy wolnych miejsc
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                Vector2d pos = new Vector2d(x, y);
                // Sprawdzamy czy trawa już tam jest (używamy gettera z mapy)
                if (!map.getGrasses().containsKey(pos)) {
                    if (y >= jungleLowerY && y < jungleUpperY) {
                        jungleFreeSpots.add(pos);
                    } else {
                        steppeFreeSpots.add(pos);
                    }
                }
            }
        }

        Vector2d chosenPos = null;
        // Zasada Pareto: 80% szans na dżunglę
        boolean tryJungle = random.nextDouble() < 0.8;

        if (tryJungle) {
            if (!jungleFreeSpots.isEmpty()) {
                chosenPos = jungleFreeSpots.get(random.nextInt(jungleFreeSpots.size()));
            } else if (!steppeFreeSpots.isEmpty()) {
                // jeśli dzungla jest pelna to sadzimy na stepie
                chosenPos = steppeFreeSpots.get(random.nextInt(steppeFreeSpots.size()));
            }
        } else {
            if (!steppeFreeSpots.isEmpty()) {
                chosenPos = steppeFreeSpots.get(random.nextInt(steppeFreeSpots.size()));
            } else if (!jungleFreeSpots.isEmpty()) {
                // jesli step jest pelny to sadzimy w dzungli
                chosenPos = jungleFreeSpots.get(random.nextInt(jungleFreeSpots.size()));
            }
        }

        if (chosenPos != null) {
            map.addGrass(new Grass(chosenPos));
        }
    }
}