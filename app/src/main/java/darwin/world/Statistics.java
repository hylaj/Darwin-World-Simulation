package darwin.world;

import darwin.model.Animal;
import java.util.List;

public class Statistics {
    private int deadAnimalsCount = 0;
    private long deadAnimalsSumAge = 0;

    public void registerDeaths(List<Animal> deadAnimals) {
        for (Animal animal : deadAnimals) {
            deadAnimalsCount++;
            deadAnimalsSumAge += animal.getAge();
        }
    }

    public double getAverageLifeSpan() {
        if (deadAnimalsCount == 0) return 0.0;
        return (double) deadAnimalsSumAge / deadAnimalsCount;
    }
}