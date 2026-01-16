package darwin.world;

import darwin.model.ValidationException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SimulationConfigTest {

    // Test sprawdza czy podanie nierealnych wymiarów mapy rzuca błąd
    @Test
    void testInvalidMapDimensions() {
        // Given
        SimulationConfig.Builder builder = SimulationConfig.builder();

        // When & Then - oczekujemy wyjątku przy ujemnej szerokości
        assertThrows(ValidationException.class, () -> builder.width(-10).build());
    }

    // Test logiczny: Koszt rozmnażania nie może być większy niż energia potrzebna do przystąpienia do niego
    @Test
    void testReproductionCostLogic() {
        // Given
        SimulationConfig.Builder builder = SimulationConfig.builder()
                .reproductionEnergy(20)
                .reproductionCost(30); // Koszt większy niż próg!

        // When & Then
        assertThrows(ValidationException.class, () -> builder.build());
    }

    // Test logiczny: Min mutacji nie może być większe niż max mutacji
    @Test
    void testMutationLogic() {
        // Given
        SimulationConfig.Builder builder = SimulationConfig.builder()
                .minMutations(10)
                .maxMutations(5);

        // When & Then
        assertThrows(ValidationException.class, () -> builder.build());
    }
}