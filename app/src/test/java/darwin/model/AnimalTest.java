package darwin.model;

import darwin.world.SimulationConfig;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class AnimalTest {


    @Test
    void shouldInheritGenesInProportionToEnergy() {
        // --- GIVEN ---
        int genomeLength = 8;
        int strongEnergy = 150;
        int weakEnergy = 50; // Suma 200 -> Proporcje 75% / 25%

        // Mock strategii mutacji (pusta) - wyłączamy mutacje, by testować czyste dziedziczenie
        IMutationStrategy noMutations = (genes, min, max) -> {};

        // Tworzymy rodziców
        Genotype strongParent = new Genotype(genomeLength);
        Genotype weakParent = new Genotype(genomeLength);

        // --- WHEN ---
        Genotype child = new Genotype(
                strongParent, weakParent,
                strongEnergy, weakEnergy,
                0, 0,
                noMutations
        );

        // --- THEN ---
        int splitPoint = (strongEnergy * genomeLength) / (strongEnergy + weakEnergy); // 6
        int[] childGenes = child.getGenes();
        int[] strongGenes = strongParent.getGenes();
        int[] weakGenes = weakParent.getGenes();

        // Wariant 1: Silniejszy z lewej
        int[] expectedLeft = spliceGenes(strongGenes, weakGenes, splitPoint);
        // Wariant 2: Silniejszy z prawej (Słabszy daje lewą część = length - splitPoint)
        int[] expectedRight = spliceGenes(weakGenes, strongGenes, genomeLength - splitPoint);

        assertTrue(Arrays.equals(childGenes, expectedLeft) || Arrays.equals(childGenes, expectedRight),
                () -> "Błąd dziedziczenia.\n" +
                        "Oczekiwano L: " + Arrays.toString(expectedLeft) + "\n" +
                        "LUB P:        " + Arrays.toString(expectedRight) + "\n" +
                        "Otrzymano:    " + Arrays.toString(childGenes));
    }

    @Test
    void shouldSplitGenesEvenlyWhenParentsHaveEqualEnergy() {
        // --- GIVEN ---
        int genomeLength = 10;
        int energy = 50; // Równa energia
        IMutationStrategy noMutations = (genes, min, max) -> {};

        Genotype p1 = new Genotype(genomeLength);
        Genotype p2 = new Genotype(genomeLength);

        // --- WHEN ---
        Genotype child = new Genotype(p1, p2, energy, energy, 0, 0, noMutations);

        // --- THEN ---
        int splitPoint = genomeLength / 2; // 5
        int[] childGenes = child.getGenes();
        int[] genesP1 = p1.getGenes();
        int[] genesP2 = p2.getGenes();

        int[] expectedV1 = spliceGenes(genesP1, genesP2, splitPoint);
        int[] expectedV2 = spliceGenes(genesP2, genesP1, splitPoint);

        assertTrue(Arrays.equals(childGenes, expectedV1) || Arrays.equals(childGenes, expectedV2),
                () -> "Przy równej energii podział powinien być równy.\n" +
                        "Otrzymano: " + Arrays.toString(childGenes));
    }

    // --- Metoda pomocnicze ---

    private int[] spliceGenes(int[] leftSource, int[] rightSource, int splitIndex) {
        int[] result = new int[leftSource.length];
        System.arraycopy(leftSource, 0, result, 0, splitIndex);
        System.arraycopy(rightSource, splitIndex, result, splitIndex, leftSource.length - splitIndex);
        return result;
    }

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