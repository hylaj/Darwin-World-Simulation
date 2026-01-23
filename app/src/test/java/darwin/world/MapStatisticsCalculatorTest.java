package darwin.world;

import darwin.model.Animal;
import darwin.model.Genotype;
import darwin.model.Vector2d;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class MapStatisticsCalculatorTest {

    @Test
    void testAverageEnergy() {
        // Given
        MapStatisticsCalculator calculator = new MapStatisticsCalculator();
        SimulationConfig config = SimulationConfig.builder().build(); // Domyślna

        Animal a1 = new Animal(new Vector2d(0,0), config); // startEnergy = 30 (domyślnie)
        Animal a2 = new Animal(new Vector2d(0,0), config);

        a1.eat();

        Map<Vector2d, List<Animal>> animals = new HashMap<>();
        animals.put(new Vector2d(0,0), List.of(a1, a2));

        // When
        double avg = calculator.getAverageEnergy(animals);

        // Then
        assertEquals(35.0, avg, 0.01);
    }

    @Test
    void testEmptyMap() {
        // Given
        MapStatisticsCalculator calculator = new MapStatisticsCalculator();
        SimulationConfig config = SimulationConfig.builder().genomeLength(5).build();

        Animal a1 = new Animal(new Vector2d(0,0), config);
        Animal a2 = new Animal(new Vector2d(0,0), config);
        Animal a3 = new Animal(new Vector2d(0,0), config);


        Map<Vector2d, List<Animal>> emptyMap = new HashMap<>();
        String popular = calculator.getMostPopularGenotype(emptyMap);

        assertEquals("-", popular, "Dla pustej mapy powinno zwrócić myślnik");
    }
}