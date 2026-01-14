
package darwin.world;

import darwin.model.ValidationException;

public record SimulationConfig(
        int width,
        int height,
        int startEnergy,
        int moveEnergy,
        int plantEnergy,
        int jungleRatio,
        int initialAnimals,
        int initialPlants,
        int reproductionEnergy,// próg energii potrzebny do rozmnażania
        int reproductionCost,// koszt stworzenia potomka
        int minMutations,
        int maxMutations,
        int genomeLength,
        boolean isFomoVariant,
        int fomoRadius,
        int fomoThreshold,
        int fomoMaxDistance
) {

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private int width = 100;
        private int height = 100;
        private int startEnergy = 30;
        private int moveEnergy = 2;
        private int plantEnergy = 10;
        private int jungleRatio = 20;
        private int initialAnimals = 15;
        private int initialPlants = 25;
        private int reproductionEnergy = 50;
        private int reproductionCost = 10;
        private int minMutations = 0;
        private int maxMutations = 5;
        private int genomeLength = 5;
        private boolean isFomoVariant = false;
        private int fomoRadius = 5;
        private int fomoThreshold = 5;
        private int fomoMaxDistance = 10;


        public Builder width(int width) { this.width = width; return this; }
        public Builder height(int height) { this.height = height; return this; }
        public Builder startEnergy(int startEnergy) { this.startEnergy = startEnergy; return this; }
        public Builder moveEnergy(int moveEnergy) { this.moveEnergy = moveEnergy; return this; }
        public Builder plantEnergy(int plantEnergy) { this.plantEnergy = plantEnergy; return this; }
        public Builder jungleRatio(int jungleRatio) { this.jungleRatio = jungleRatio; return this; }
        public Builder initialAnimals(int initialAnimals) { this.initialAnimals = initialAnimals; return this; }
        public Builder initialPlants(int initialPlants) { this.initialPlants = initialPlants; return this; }
        public Builder reproductionEnergy(int reproductionEnergy) { this.reproductionEnergy = reproductionEnergy; return this; }
        public Builder reproductionCost(int reproductionCost) { this.reproductionCost = reproductionCost; return this; }
        public Builder minMutations(int minMutations) { this.minMutations = minMutations; return this; }
        public Builder maxMutations(int maxMutations) { this.maxMutations = maxMutations; return this; }
        public Builder genomeLength(int genomeLength) { this.genomeLength = genomeLength; return this; }
        public Builder isFomoVariant(boolean isFomoVariant) { this.isFomoVariant = isFomoVariant; return this; }
        public Builder fomoRadius(int fomoRadius) { this.fomoRadius = fomoRadius; return this; }
        public Builder fomoThreshold(int fomoThreshold) { this.fomoThreshold = fomoThreshold; return this; }
        public Builder fomoMaxDistance(int fomoMaxDistance) { this.fomoMaxDistance = fomoMaxDistance; return this; }


        public SimulationConfig build() {
            // DODAĆ TU WALIDACJĘ
            if (minMutations > maxMutations) {
                throw new ValidationException("Min mutacji nie może być większe niż max");
            }

            return new SimulationConfig(
                    width, height, startEnergy, moveEnergy, plantEnergy,
                    jungleRatio, initialAnimals, initialPlants,
                    reproductionEnergy, reproductionCost,
                    minMutations, maxMutations, genomeLength,
                    isFomoVariant, fomoRadius, fomoThreshold, fomoMaxDistance
            );
        }
    }
}