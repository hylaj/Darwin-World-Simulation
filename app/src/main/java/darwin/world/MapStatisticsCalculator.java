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
        int totalFields = map.getWidth() * map.getHeight();
        Set<Vector2d> occupied = new HashSet<>(map.getGrasses().keySet());// set = unikalne zliczanie pol
        occupied.addAll(map.getAnimals().keySet());
        return totalFields - occupied.size();
    }

    public double getAverageEnergy(Map<Vector2d, List<Animal>> animals) {
        return animals.values().stream()
                .flatMap(List::stream)    //flatMap pozwala iterować po wszystkich zwierzętach ignorując podział na pola
                .mapToInt(Animal::getEnergy)
                .average()
                .orElse(0.0); // zabezpieczenie przed dzieleniem przez 0 (pusta mapa)
    }

    public double getAverageChildrenCount(Map<Vector2d, List<Animal>> animals) {
        return animals.values().stream()
                .flatMap(List::stream)
                .mapToInt(Animal::getChildrenCount)
                .average().orElse(0.0);
    }

    public String getMostPopularGenotype(Map<Vector2d, List<Animal>> animals) {
        // To jest najbardziej złożony Stream w projekcie.
        return animals.values().stream()
                .flatMap(List::stream)
                .collect(Collectors.groupingBy(Animal::getGenotype, Collectors.counting()))  // Klucz=Genotyp, wartosc=liczbaWystapien
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(entry -> entry.getKey().toString())
                .orElse("-");                                                                // "-" jeśli nie ma zwierząt
    }
}