package darwin.model;

import darwin.world.DarwinMap;
import java.util.*;

public class WorldLifeCycle {// oddzielenie logiki cyklu życia od danych i wątku

    private final ConflictResolver conflictResolver = new ConflictResolver();

    public void runRemoveDead(DarwinMap map) {
        map.removeDeadData();
    }

    public void runMovement(DarwinMap map) {
        List<Animal> allAnimals = map.getAllAnimals();  //  lista wszystkich zwierząt przed wyczyszczeniem mapy

        map.clearAnimals(); // czyszczenie mapy (bo pozycja jest kluczem w hashMapie)

        for (Animal animal : allAnimals) {
            animal.move(map);
            map.place(animal); // ponowne wstawienie pod nowy klucz (pozycje)
        }
    }

    public void runConsumption(DarwinMap map) {
        Set<Vector2d> grassPositions = new HashSet<>(map.getGrasses().keySet());

        for (Vector2d position : grassPositions) {
            List<Animal> animalsAtPosition = map.getAnimalsAt(position);

            // Sprawdzenie czy na polu z trawą stoi jakieś zwierzę
            if (animalsAtPosition != null && !animalsAtPosition.isEmpty()) {
                List<Animal> candidates = conflictResolver.sortAndShuffle(animalsAtPosition);

                //szukanie pierwszego ktory moze zjesc
                for (Animal candidate : candidates) {
                    if (candidate.canEat()) {
                        candidate.eat();
                        map.removeGrass(position);
                        break; // Tylko 1 zwierzę zjada roślinę
                    }
                }
            }
        }
    }

    public void runReproduction(DarwinMap map) {
        List<Animal> children = new ArrayList<>();

        for (List<Animal> animalsAtPosition : map.getAnimals().values()) { // iterowanie po polach mapy gdzie są zwierzęta
            if (animalsAtPosition.size() >= 2) {
                List<Animal> candidates = conflictResolver.sortAndShuffle(animalsAtPosition); // wybieranie rodziców
                Animal parent1 = candidates.get(0);
                Animal parent2 = candidates.get(1);

                if (parent1.canReproduce() && parent2.canReproduce()) {   // sprawdzenie progu energii
                    Animal child = parent1.reproduce(parent2);
                    if (child != null) {
                        children.add(child);
                    }
                }
            }
        }

        for (Animal child : children) { //po zakończeniu pętli rozmnażania wstawiamy dzieci na mapę
            map.place(child);
        }
    }

    public void runGrassGrowth(DarwinMap map) {
        map.getGrassStrategy().growGrass(map); // Wzorzec Strategia
    }
}