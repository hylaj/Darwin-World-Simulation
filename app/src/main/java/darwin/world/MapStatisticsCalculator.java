package darwin.world;

import darwin.model.Animal;
import darwin.model.Vector2d;
import java.util.*;
import java.util.stream.Collectors;

public class MapStatisticsCalculator {

    public int getAnimalCount(Map<Vector2d, List<Animal>> animals) {
        return animals.values().stream().mapToInt(List::size).sum();
    }

    public int getFreeFieldsCount(DarwinMap map) {
        // ZMIANA: Użycie map.getWidth() i map.getHeight() zgodnie z Prawem Demeter
        int totalFields = map.getWidth() * map.getHeight();
        Set<Vector2d> occupied = new HashSet<>(map.getGrasses().keySet());
        occupied.addAll(map.getAnimals().keySet());
        return totalFields - occupied.size();
    }

    public double getAverageEnergy(Map<Vector2d, List<Animal>> animals) {
        return animals.values().stream()
                .flatMap(List::stream)
                .mapToInt(Animal::getEnergy)
                .average().orElse(0.0);
    }

    public double getAverageChildrenCount(Map<Vector2d, List<Animal>> animals) {
        return animals.values().stream()
                .flatMap(List::stream)
                .mapToInt(Animal::getChildrenCount)
                .average().orElse(0.0);
    }

    public String getMostPopularGenotype(Map<Vector2d, List<Animal>> animals) {
        return animals.values().stream()
                .flatMap(List::stream)
                .collect(Collectors.groupingBy(Animal::getGenotype, Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue()) // Szukamy tego z największą liczbą wystąpień
                .map(entry -> entry.getKey().toString()) // Zamieniamy na tekst (dzięki metodzie toString w Genotype)
                .orElse("-"); // Jeśli brak zwierząt
    }
}