package darwin.model;

import java.util.*;

public class ConflictResolver {
    // mieszanie przed posortowaniem, jesli wierzaki mają identyczne statystyki to wygrywa losowy
    public List<Animal> sortAndShuffle(List<Animal> animals) {
        if (animals == null || animals.isEmpty()) return new ArrayList<>();
        List<Animal> copy = new ArrayList<>(animals);
        Collections.shuffle(copy);
        copy.sort(Comparator.reverseOrder());
        return copy;
    }
}