package darwin.model;

import darwin.world.SimulationConfig;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AnimalTest {

    // Test sprawdza PRIORYTET 1: Zwierzę z większą energią wygrywa w compareTo
    @Test
    void testCompareToFirstPriorityEnergy() {
        // Given - prosta konfiguracja
        SimulationConfig config = SimulationConfig.builder()
                .startEnergy(100)
                .reproductionEnergy(50)
                .reproductionCost(10)
                .build();

        Animal strong = new Animal(new Vector2d(0,0), config); // Ma np. 30 energii (domyślnie)
        Animal weak = new Animal(new Vector2d(0,0), config);

        // Zmniejszamy energię 'weak' poprzez wywołanie ruchu (lub reprodukcji - tu symulujemy stratę)
        // Zakładamy, że reproduce zabiera energię. Stwórzmy partnera-atrapę.
        weak.reproduce(new Animal(new Vector2d(0,0), config));
        // weak stracił "cost", więc strong.energy > weak.energy

        // When
        int result = strong.compareTo(weak);

        // Then - wynik dodatni oznacza, że strong jest "większy/lepszy"
        assertTrue(result > 0, "Zwierzę z większą energią powinno wygrać");
    }

    // Test sprawdza PRIORYTET 2: Przy równej energii wygrywa starsze zwierzę
    @Test
    void testCompareToSecondPriorityAge() {
        // Given
        SimulationConfig config = SimulationConfig.builder().build();
        Animal old = new Animal(new Vector2d(0,0), config);
        Animal young = new Animal(new Vector2d(0,0), config);

        // Postarzamy jedno zwierzę
        old.getOlder();
        // Stan: Energie równe, old.age=1, young.age=0

        // When
        int result = old.compareTo(young);

        // Then
        assertTrue(result > 0, "Starsze zwierzę powinno wygrać przy równej energii");
    }

    // Test sprawdza czy rozmnażanie poprawnie tworzy dziecko i odejmuje energię rodzicom
    @Test
    void testReproductionSuccess() {
        // Given
        SimulationConfig config = SimulationConfig.builder()
                .startEnergy(50)
                .reproductionEnergy(20) // Wymagane minimum
                .reproductionCost(10)   // Koszt
                .build();

        Animal p1 = new Animal(new Vector2d(2,2), config); // 50 energii
        Animal p2 = new Animal(new Vector2d(2,2), config); // 50 energii

        // When
        Animal child = p1.reproduce(p2);

        // Then
        assertNotNull(child, "Dziecko powinno powstać");
        assertEquals(40, p1.getEnergy(), "Rodzic 1 traci 10 energii");
        assertEquals(40, p2.getEnergy(), "Rodzic 2 traci 10 energii");
        assertEquals(20, child.getEnergy(), "Dziecko ma sumę kosztów (10+10)");
        assertEquals(p1.getPosition(), child.getPosition(), "Dziecko jest na tym samym polu");
    }

    // Test sprawdza przypadek graniczny: Rodzice mają za mało energii na rozmnażanie
    @Test
    void testReproductionFailLowEnergy() {
        // Given - ustawiamy bardzo wysokie wymagania
        SimulationConfig config = SimulationConfig.builder()
                .startEnergy(10)        // Zwierzę ma 10
                .reproductionEnergy(50) // Wymaga 50
                .build();

        Animal p1 = new Animal(new Vector2d(1,1), config);
        Animal p2 = new Animal(new Vector2d(1,1), config);

        // When
        Animal child = p1.reproduce(p2);

        // Then
        assertNull(child, "Rozmnażanie nie powinno zajść");
        assertEquals(10, p1.getEnergy(), "Energia nie powinna zostać pobrana");
    }

    // Test sprawdza czy zwierzę umiera (isDead) po utracie energii
    @Test
    void testIsDead() {
        // Given
        SimulationConfig config = SimulationConfig.builder()
                .startEnergy(50)
                .reproductionEnergy(20)
                .reproductionCost(10)
                .build();

        Animal parent = new Animal(new Vector2d(1,1), config);

        // When
        Animal deadAnimal = new Animal(parent, parent, 0, 0); //tworzymy instancję zwierzęcia, które od razu ma 0 energii

        // Then
        assertTrue(deadAnimal.isDead(), "Zwierzę z energią 0 powinno być martwe (isDead == true)");

        //when&then
        Animal negativeEnergyAnimal = new Animal(parent, parent, -5, 0);
        assertTrue(negativeEnergyAnimal.isDead(), "Zwierzę z ujemną energią też powinno być martwe");

    }
}