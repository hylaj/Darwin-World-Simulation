package darwin.world;

import darwin.model.Grass;
import darwin.model.Vector2d;
import org.junit.jupiter.api.Test;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

class JungleGrassStrategyTest {

    @Test
    void testJungleGrowthRatio() {
        // Given - Mapa 10x10. Dżungla (20%) to 2 wiersze na środku (indeksy 4 i 5).
        // Reszta (0-3 i 6-9) to step.
        SimulationConfig config = SimulationConfig.builder()
                .width(10)
                .height(10)
                .jungleRatio(20)
                .initialPlants(0)
                .initialAnimals(0)
                .dailyPlantsGrow(1)
                .build();

        DarwinMap map = new DarwinMap(config);

        JungleGrassStrategy strategy = new JungleGrassStrategy();
        int jungleCount = 0;
        int steppeCount = 0;
        int trials = 10000;

        // When
        for (int i = 0; i < trials; i++) {
            strategy.growGrass(map);
            if (map.getGrasses().size() > 0) {
                Vector2d pos = map.getGrasses().keySet().iterator().next();
                int y = pos.getY();
                if (y >= 4 && y <= 5) {
                    jungleCount++;
                } else {
                    steppeCount++;
                }
                map.removeGrass(pos);
            }
        }

        // Then
        double junglePercentage = (double) jungleCount / trials * 100;
        System.out.println("Procent trawy w dżungli: " + junglePercentage + "%");
        assertTrue(junglePercentage > 79.0 && junglePercentage < 81.0,
                "Trawa powinna rosnąć w dżungli w około 80% przypadków (statystyka)");
    }
}