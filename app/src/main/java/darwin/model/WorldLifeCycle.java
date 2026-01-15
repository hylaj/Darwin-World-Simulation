package darwin.model;

import darwin.world.DarwinMap;
import java.util.*;

public class WorldLifeCycle {

    private final ConflictResolver conflictResolver = new ConflictResolver();

    public void runRemoveDead(DarwinMap map) {
        map.removeDeadData();
    }

    public void runMovement(DarwinMap map) {
        List<Animal> allAnimals = map.getAllAnimals();

        map.clearAnimals();

        for (Animal animal : allAnimals) {
            animal.move(map);
            map.place(animal);
        }
    }

    public void runConsumption(DarwinMap map) {
        Set<Vector2d> grassPositions = new HashSet<>(map.getGrasses().keySet());

        for (Vector2d position : grassPositions) {
            List<Animal> animalsAtPosition = map.getAnimalsAt(position);

            if (animalsAtPosition != null && !animalsAtPosition.isEmpty()) {
                List<Animal> candidates = conflictResolver.sortAndShuffle(animalsAtPosition);

                for (Animal candidate : candidates) {
                    if (candidate.canEat()) {
                        candidate.eat();
                        map.removeGrass(position);
                        break;
                    }
                }
            }
        }
    }

    public void runReproduction(DarwinMap map) {
        List<Animal> children = new ArrayList<>();

        for (List<Animal> animalsAtPosition : map.getAnimals().values()) {
            if (animalsAtPosition.size() >= 2) {
                List<Animal> candidates = conflictResolver.sortAndShuffle(animalsAtPosition);
                Animal parent1 = candidates.get(0);
                Animal parent2 = candidates.get(1);

                if (parent1.canReproduce() && parent2.canReproduce()) {
                    Animal child = parent1.reproduce(parent2);
                    if (child != null) {
                        children.add(child);
                    }
                }
            }
        }

        for (Animal child : children) {
            map.place(child);
        }
    }

    public void runGrassGrowth(DarwinMap map) {
        // Delegujemy do strategii zapisanej w mapie (lub configu)
        map.getGrassStrategy().growGrass(map);
    }
}