package darwin.world;

import darwin.model.Animal;
import darwin.model.Grass;
import darwin.model.Vector2d;
import darwin.model.IPositionChangeObserver;

import java.util.*;

public class DarwinMap {

    private final Map<Vector2d, List<Animal>> animals = new HashMap<>();
    private final Map<Vector2d, Grass> grasses = new HashMap<>();
    private final SimulationConfig config;
    private final List<IMapObserver> observers = new ArrayList<>();
    private final Random random = new Random();

    // 1. Zmień konstruktor
    public DarwinMap(SimulationConfig config) {
        this.config = config;
        initializeAnimals(); // <--- DODAJ TO WYWOŁANIE
    }

    // 2. Dodaj tę metodę (najlepiej pod konstruktorem)
    private void initializeAnimals() {
        for (int i = 0; i < config.initialAnimals(); i++) {
            // Losujemy pozycję na mapie
            Vector2d position = new Vector2d(
                    random.nextInt(config.width()),
                    random.nextInt(config.height())
            );

            // Tworzymy zwierzaka (korzystając z Twojego konstruktora w Animal)
            Animal animal = new Animal(position, config);

            // Wstawiamy go na mapę
            place(animal);
        }
    }

    public void place(Animal animal) {
        Vector2d position = animal.getPosition();
        // tworzenie listy, jeśli jej nie ma i dodanie zwierzaka
        animals.computeIfAbsent(position, k -> new ArrayList<>()).add(animal);
    }

    public void moveAnimals() {
        // kopia listy żeby nie modyfikować podczas iteracji
        List<Animal> allAnimals = new ArrayList<>();
        for (List<Animal> list : animals.values()) {
            allAnimals.addAll(list);
        }
        animals.clear();

        //każde zwierzę wykonuje ruch
        for (Animal animal : allAnimals) {
            animal.move(this);
            if (!animal.isDead()) {
                place(animal);
            }
        }
        //notifyObservers();
    }

    public boolean isOccupied(Vector2d position) {
        return animals.containsKey(position) && !animals.get(position).isEmpty();
    }

    public List<Animal> objectAt(Vector2d position) {
        // Zwraca pustą listę zamiast null, jeśli pole jest puste
        return animals.getOrDefault(position, Collections.emptyList());
    }


    public void removeDeadAnimals() {
        // jednym przejściem czyścimy listy z martwych i usuwamy puste pola z mapy
        animals.entrySet().removeIf(entry -> {
            List<Animal> list = entry.getValue();
            list.removeIf(Animal::isDead);
            return list.isEmpty();
        });
    }

/*Jeśli zrobimy statystk (+2 pky) to removeDeadAnimals będzie zwracać liste  deadAnimals
    public List<Animal> removeDeadAnimals() {
        List<Animal> deadAnimals = new ArrayList<>();

        animals.values().forEach(list -> {
            list.stream()
                    .filter(Animal::isDead)
                    .forEach(deadAnimals::add);

            list.removeIf(Animal::isDead);
        });

        animals.values().removeIf(List::isEmpty);

        return deadAnimals;
    }*/

    public void consumption() {
        Set<Vector2d> grassPositions = new HashSet<>(grasses.keySet());

        for (Vector2d position : grassPositions) {
            List<Animal> animalsAtPosition = animals.get(position);

            // jeśli na polu ze zwierzakami jest trawa
            if (animalsAtPosition != null && !animalsAtPosition.isEmpty()) {
                // sortujemy, najsilniejszy je pierwszy
                animalsAtPosition.sort(Comparator.reverseOrder());
                Animal winner = animalsAtPosition.get(0);

                winner.eat();
                grasses.remove(position); // trawa znika z mapy
            }
        }
    }

    public void reproduction() {
        List<Animal> children = new ArrayList<>(); // lista na nowe dzieci

        for (List<Animal> animalsAtPosition : animals.values()) {
            if (animalsAtPosition.size() >= 2) {
                // wybieramy dwóch najsilniejszych rodziców
                animalsAtPosition.sort(Comparator.reverseOrder());
                Animal parent1 = animalsAtPosition.get(0);
                Animal parent2 = animalsAtPosition.get(1);

                // Sprawdzamy czy mają wystarczająco energii
                if (parent1.getEnergy() >= config.reproductionEnergy() &&
                        parent2.getEnergy() >= config.reproductionEnergy()) {

                    children.add(parent1.reproduce(parent2));
                }
            }
        }
        // Stawiamy wszystkie urodzone dzieci na mapie
        for (Animal child : children) {
            place(child);
        }
    }

    public void growGrass() {
        int plantsToGrow = config.initialPlants();

        for (int i = 0; i < plantsToGrow; i++) {
            plantOneGrass();
        }
    }

    private void plantOneGrass() {
        int width = config.width();
        int height = config.height();

        // Wyliczamy równik
        int jungleHeight = (int) (height * config.jungleRatio() / 100.0);
        int jungleLowerY = (height - jungleHeight) / 2;
        int jungleUpperY = jungleLowerY + jungleHeight;

        List<Vector2d> jungleFreeSpots = new ArrayList<>();
        List<Vector2d> steppeFreeSpots = new ArrayList<>();

        // Szukamy wolnych miejsc
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                Vector2d pos = new Vector2d(x, y);
                if (!grasses.containsKey(pos)) {
                    if (y >= jungleLowerY && y < jungleUpperY) {
                        jungleFreeSpots.add(pos);
                    } else {
                        steppeFreeSpots.add(pos);
                    }
                }
            }
        }

        Vector2d chosenPos = null;
        // Zasada Pareto: 80% szans na dżunglę
        boolean tryJungle = random.nextDouble() < 0.8;

        if (tryJungle) {
            if (!jungleFreeSpots.isEmpty()) {
                chosenPos = jungleFreeSpots.get(random.nextInt(jungleFreeSpots.size()));
            } else if (!steppeFreeSpots.isEmpty()) {
                // jeśli dzungla jest pelna to sadzimy na stepie
                chosenPos = steppeFreeSpots.get(random.nextInt(steppeFreeSpots.size()));
            }
        } else {
            if (!steppeFreeSpots.isEmpty()) {
                chosenPos = steppeFreeSpots.get(random.nextInt(steppeFreeSpots.size()));
            } else if (!jungleFreeSpots.isEmpty()) {
                // jesli step jest pelny to sadzimy w dzungli
                chosenPos = jungleFreeSpots.get(random.nextInt(jungleFreeSpots.size()));
            }
        }

        if (chosenPos != null) {
            grasses.put(chosenPos, new Grass(chosenPos));
        }
    }

    // do FOMO
    public List<Animal> getAnimalsInRadius(Vector2d center, int radius) {
        List<Animal> neighbors = new ArrayList<>();
        for (List<Animal> animalList : animals.values()) {
            for (Animal animal : animalList) {
                if (animal.getPosition().distance(center) <= radius) {
                    neighbors.add(animal);
                }
            }
        }
        return neighbors;
    }

    public boolean canMoveTo(Vector2d position) {
        return position.getY() >= 0 && position.getY() < config.height();
    }

    public Vector2d normalizePosition(Vector2d position) {
        int newX = position.getX();
        int width = config.width();

        if (newX < 0) {
            newX = width - 1; // Przeskok z lewej na prawą
        } else if (newX >= width) {
            newX = 0;         // Przeskok z prawej na lewą
        }

        // Y się nie zmienia, bo ta metoda zakłada, że canMoveTo już przeszło
        return new Vector2d(newX, position.getY());
    }

    public void mapChanged() {
        notifyObservers();
    }

    //Obsługa obserwatorów
    public void addObserver(IMapObserver observer) {
        observers.add(observer);
    }

    private void notifyObservers() {
        for (IMapObserver observer : observers) {
            observer.mapChanged(this);
        }
    }

    // gettery
    public SimulationConfig getConfig() {
        return config;
    }

    public Map<Vector2d, List<Animal>> getAnimals() {
        return Collections.unmodifiableMap(animals);
    }

    public Map<Vector2d, Grass> getGrasses() {
        return Collections.unmodifiableMap(grasses);
    }
}