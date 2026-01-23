package darwin.world;

public record SimulationConfig(
        int width,
        int height,
        int startEnergy,
        int moveEnergy,
        int plantEnergy,
        int jungleRatio,      // np. 20 %
        int initialAnimals,
        int initialPlants,
        int reproductionEnergy, // próg energii potrzebny do rozmnażania
        int reproductionCost,   // koszt stworzenia potomka
        int minMutations,
        int maxMutations,
        int genomeLength,
        boolean isFomoVariant,
        int fomoRadius,
        int fomoThreshold,
        int fomoMaxDistance
) {
}