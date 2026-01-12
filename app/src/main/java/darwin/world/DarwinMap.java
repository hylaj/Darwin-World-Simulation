package darwin.world;

import darwin.model.Animal;
import darwin.model.Grass;
import darwin.model.Vector2d;
import java.util.*;

public class DarwinMap {

    private final Map<Vector2d, List<Animal>> animals = new HashMap<>();
    private final Map<Vector2d, Grass> grasses = new HashMap<>();
    private final SimulationConfig config;
    private final List<IMapObserver> observers = new ArrayList<>();
    private final Random random = new Random();
    private final Statistics statistics = new Statistics();
    private final IMapTopology topology;
    private final IGrassGrowthStrategy grassStrategy;
    private final MapStatisticsCalculator statsCalculator;

    public DarwinMap(SimulationConfig config) {
        this.config = config;
        this.topology = new GlobeTopology(config.width(), config.height());
        this.grassStrategy = new JungleGrassStrategy();
        this.statsCalculator = new MapStatisticsCalculator();
        initializeAnimals();
    }

    private void initializeAnimals() {
        for (int i = 0; i < config.initialAnimals(); i++) {
            Vector2d position = new Vector2d(
                    random.nextInt(config.width()),
                    random.nextInt(config.height())
            );
            Animal animal = new Animal(position, config);
            place(animal);
        }
    }

    public void place(Animal animal) {
        Vector2d position = animal.getPosition();
        // tworzenie listy, jeśli jej nie ma i dodanie zwierzaka
        animals.computeIfAbsent(position, k -> new ArrayList<>()).add(animal);
    }

    public void addGrass(Grass grass) {
        grasses.put(grass.getPosition(), grass);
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
            //animal.getOlder();
            place(animal);
        }
        //notifyObservers();
    }

    public void removeDeadAnimals() {
        List<Animal> deadAnimals = new ArrayList<>();

        animals.values().forEach(list -> {
            list.stream()
                    .filter(Animal::isDead)
                    .forEach(deadAnimals::add);

            list.removeIf(Animal::isDead);
        });

        animals.values().removeIf(List::isEmpty);

        statistics.registerDeaths(deadAnimals);
    }

    public void consumption() {
        Set<Vector2d> grassPositions = new HashSet<>(grasses.keySet());

        for (Vector2d position : grassPositions) {
            List<Animal> animalsAtPosition = animals.get(position);

            // jeśli na polu ze zwierzakami jest trawa
            if (animalsAtPosition != null && !animalsAtPosition.isEmpty()) {
                List<Animal> candidates = sortAndShuffle(animalsAtPosition);

                // Szukamy pierwszego, który NIE ma FOMO
                for (Animal candidate : candidates) {
                    if (candidate.canEat()) {
                        candidate.eat();
                        grasses.remove(position); // Trawa zjedzona
                        break; // Tylko jeden je
                    }
                }
            }
        }
    }

    public void reproduction() {
        // Kopia list, bo będziemy dodawać nowe dzieci do mapy w trakcie pętli
        // (alternatywnie można zbierać dzieci do osobnej listy i dodać na koniec)
        List<Animal> children = new ArrayList<>();

        for (List<Animal> animalsAtPosition : animals.values()) {
            if (animalsAtPosition.size() >= 2) {
                List<Animal> candidates = sortAndShuffle(animalsAtPosition);
                Animal parent1 = candidates.get(0);
                Animal parent2 = candidates.get(1);

                // Sprawdzamy czy mogą się rozmnażać (energia + brak FOMO)
                if (parent1.canReproduce() && parent2.canReproduce()) {
                    Animal child = parent1.reproduce(parent2);
                    if (child != null) {
                        children.add(child);
                    }
                }
            }
        }

        // Dodajemy dzieci na mapę
        for (Animal child : children) {
            place(child);
        }
    }

    private List<Animal> sortAndShuffle(List<Animal> animals) {
        List<Animal> copy = new ArrayList<>(animals);
        // 1. Tasujemy, żeby przy remisach kolejność była losowa
        Collections.shuffle(copy);
        // 2. Sortujemy malejąco (najsilniejsi na początku)
        // Sortowanie zachowa losową kolejność elementów równych (jeśli algorytm jest stabilny)
        // lub i tak wymieszało je shuffle.
        copy.sort(Comparator.reverseOrder());
        return copy;
    }

    public void growGrass() {
        grassStrategy.growGrass(this);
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
        return topology.canMoveTo(position);
    }

    public Vector2d normalizePosition(Vector2d position) {
        return topology.normalizePosition(position);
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

    // STATYSTYKI

    //liczba wszystkich zwierzkow
    public int getAnimalCount() {
        return statsCalculator.getAnimalCount(animals);
    }

    //lixzba wszytskich roślin
    public int getGrassCount() {
        return grasses.size();
    }

    //liczba wolnych pol
    public int getFreeFieldsCount() {
        return statsCalculator.getFreeFieldsCount(this);
    }

    //średni poziom energii dla żyjących zwierzaków
    public double getAverageEnergy() {
        return statsCalculator.getAverageEnergy(animals);
    }

    // średnia długość zycia
    public double getAverageLifeSpan() {
        return statistics.getAverageLifeSpan();
    }

    // średnia liczba dzieci
    public double getAverageChildrenCount() {
        return statsCalculator.getAverageChildrenCount(animals);
    }

    //najpopularniejszy genotyp
    public String getMostPopularGenotype() {
        return statsCalculator.getMostPopularGenotype(animals);
    }
}