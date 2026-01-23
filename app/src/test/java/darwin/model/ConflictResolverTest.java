package darwin.model;

import darwin.world.SimulationConfig;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ConflictResolverTest {
    @Test
    void testFullPriorityChain() {
        // Given
        SimulationConfig config = SimulationConfig.builder().build();
        ConflictResolver resolver = new ConflictResolver();

        // Zwierzak A: Najsłabszy energią
        Animal a = new Animal(new Vector2d(0,0), config);
        setStats(a, 50, 10, 0);

        // Zwierzak B: Średni - wygrywa energią z A, przegrywa wiekiem z C
        Animal b = new Animal(new Vector2d(0,0), config);
        setStats(b, 100, 5, 0);

        // Zwierzak C: Wygrywa wiekiem z B
        Animal c = new Animal(new Vector2d(0,0), config);
        setStats(c, 100, 10, 0);

        // Zwierzak D: Najsilniejszy - wygrywa dziećmi z C
        Animal d = new Animal(new Vector2d(0,0), config);
        setStats(d, 100, 10, 5);

        List<Animal> messyList = Arrays.asList(a, b, c, d);

        // When
        List<Animal> sorted = resolver.sortAndShuffle(messyList);

        // Then
        // Oczekiwana kolejność: D, C, B, A
        assertEquals(d, sorted.get(0), "D powinien wygrać (liczba dzieci)");
        assertEquals(c, sorted.get(1), "C powinien być drugi (wiek)");
        assertEquals(b, sorted.get(2), "B powinien być trzeci (energia)");
        assertEquals(a, sorted.get(3), "A powinien być ostatni");
    }

    // Helper do ustawiania statystyk (Reflection, żeby nie psuć enkapsulacji publicznymi setterami)
    private void setStats(Animal anim, int energy, int age, int children) {
        try {
            var fEnergy = Animal.class.getDeclaredField("energy");
            fEnergy.setAccessible(true);
            fEnergy.setInt(anim, energy);

            var fAge = Animal.class.getDeclaredField("age");
            fAge.setAccessible(true);
            fAge.setInt(anim, age);

            var fChildren = Animal.class.getDeclaredField("childrenCount");
            fChildren.setAccessible(true);
            fChildren.setInt(anim, children);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
