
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
        int dailyPlantsGrow,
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

    private static final int MIN_MAP_SIZE = 5;
    private static final int MAX_MAP_SIZE = 200;
    private static final int MAX_ENERGY_VALUE = 1000;
    private static final int MAX_GENOME_LENGTH = 100;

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
        private int initialPlants = 250;
        private int dailyPlantsGrow = 50;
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
        public Builder dailyPlantsGrow(int dailyPlantsGrow) {this.dailyPlantsGrow = dailyPlantsGrow; return this;}
        public Builder reproductionEnergy(int reproductionEnergy) { this.reproductionEnergy = reproductionEnergy; return this; }
        public Builder reproductionCost(int reproductionCost) { this.reproductionCost = reproductionCost; return this; }
        public Builder minMutations(int minMutations) { this.minMutations = minMutations; return this; }
        public Builder maxMutations(int maxMutations) { this.maxMutations = maxMutations; return this; }
        public Builder genomeLength(int genomeLength) { this.genomeLength = genomeLength; return this; }
        public Builder isFomoVariant(boolean isFomoVariant) { this.isFomoVariant = isFomoVariant; return this; }
        public Builder fomoRadius(int fomoRadius) { this.fomoRadius = fomoRadius; return this; }
        public Builder fomoThreshold(int fomoThreshold) { this.fomoThreshold = fomoThreshold; return this; }
        public Builder fomoMaxDistance(int fomoMaxDistance) { this.fomoMaxDistance = fomoMaxDistance; return this; }


        private void validateRange(int value, int min, int max, String fieldName) {
            if (value < min || value > max) {
                throw new ValidationException(
                        String.format("%s musi być w zakresie [%d, %d]. Podano: %d", fieldName, min, max, value)
                );
            }
        }

        public SimulationConfig build() {


            validateRange(width, MIN_MAP_SIZE, MAX_MAP_SIZE, "Szerokość mapy");
            validateRange(height, MIN_MAP_SIZE, MAX_MAP_SIZE, "Wysokość mapy");

            validateRange(jungleRatio, 0, 100, "Stosunek dżungli");

            int mapArea = width * height;
            validateRange(initialAnimals, 0, mapArea, "Liczba zwierząt");
            validateRange(initialPlants, 0, mapArea, "Liczba roślin");
            validateRange(dailyPlantsGrow, 0, mapArea, "Rośliny na dzień");

            validateRange(startEnergy, 1, MAX_ENERGY_VALUE, "Energia startowa");
            validateRange(moveEnergy, 0, 100, "Koszt ruchu");
            validateRange(plantEnergy, 0, 100, "Energia z rośliny");
            validateRange(reproductionEnergy, 1, MAX_ENERGY_VALUE, "Energia do rozmnażania");
            validateRange(reproductionCost, 1, MAX_ENERGY_VALUE, "Koszt rozmnażania");

            validateRange(genomeLength, 1, MAX_GENOME_LENGTH, "Długość genomu");
            validateRange(minMutations, 0, genomeLength, "Minimalna liczba mutacji");
            validateRange(maxMutations, 0, genomeLength, "Maksymalna liczba mutacji");

            if (minMutations > maxMutations) {
                throw new ValidationException("Min. mutacji nie może być większe niż max. mutacji ");
            }

            if (reproductionCost >= reproductionEnergy) {
                throw new ValidationException("Koszt rozmnażania musi być mniejszy niż wymagana energia (inaczej rodzic umrze)");
            }

            if (isFomoVariant) {
                // Promień nie może być większy niż cała mapa
                int maxPossibleRadius = Math.max(width, height);
                validateRange(fomoRadius, 1, maxPossibleRadius, "Promień FOMO");

                // Próg nie może być większy niż początkowa liczba zwierząt
                validateRange(fomoThreshold, 1, initialAnimals, "Próg FOMO");

                validateRange(fomoMaxDistance, 1, maxPossibleRadius, "Maks. dystans FOMO");
            }


            return new SimulationConfig(
                    width, height, startEnergy, moveEnergy, plantEnergy,
                    jungleRatio, initialAnimals, initialPlants, dailyPlantsGrow,
                    reproductionEnergy, reproductionCost,
                    minMutations, maxMutations, genomeLength,
                    isFomoVariant, fomoRadius, fomoThreshold, fomoMaxDistance
            );
        }
    }
}