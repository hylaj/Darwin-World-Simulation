package darwin.world;

import darwin.model.Animal;
import darwin.model.Grass;
import darwin.model.Vector2d;
import darwin.model.WorldLifeCycle; // Import nowej klasy
import java.util.*;

public class DarwinMap {

    private final Map<Vector2d, List<Animal>> animals = new HashMap<>();
    private final Map<Vector2d, Grass> grasses = new HashMap<>();
    private final SimulationConfig config;
    private final IMapTopology topology;
    private final IGrassGrowthStrategy grassStrategy;
    private final WorldLifeCycle lifeCycle = new WorldLifeCycle();
    private final List<IMapObserver> observers = new ArrayList<>();
    private final Statistics statistics = new Statistics();
    private final MapStatisticsCalculator statsCalculator = new MapStatisticsCalculator();
    private final Random random = new Random();

    public DarwinMap(SimulationConfig config) {
        this.config = config;
        this.topology = new GlobeTopology(config.width(), config.height());
        this.grassStrategy = new JungleGrassStrategy();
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


    public void consumption() {
        lifeCycle.runConsumption(this);
    }

    public void reproduction() {
        lifeCycle.runReproduction(this);
    }

    public void removeDeadAnimals() {
        lifeCycle.runRemoveDead(this);
    }


    public void place(Animal animal) {
        if (topology.canMoveTo(animal.getPosition())) {
            animals.computeIfAbsent(animal.getPosition(), k -> new ArrayList<>()).add(animal);
        }
    }

    public void moveAnimals() {
        List<Animal> allAnimals = new ArrayList<>();
        for (List<Animal> list : animals.values()) {
            allAnimals.addAll(list);
        }
        animals.clear();

        for (Animal animal : allAnimals) {
            animal.move(this);
            place(animal);
        }
    }

    public void growGrass() {
        grassStrategy.growGrass(this);
    }


    public void removeGrass(Vector2d position) {
        grasses.remove(position);
    }

    public List<Animal> getAnimalsAt(Vector2d position) {
        return animals.get(position);
    }

    public void removeDeadInternal() {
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


    public void addGrass(Grass grass) {
        grasses.put(grass.getPosition(), grass);
    }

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

    public boolean canMoveTo(Vector2d position) { return topology.canMoveTo(position); }
    public Vector2d normalizePosition(Vector2d position) { return topology.normalizePosition(position); }
    public void mapChanged() { notifyObservers(); }
    public void addObserver(IMapObserver observer) { observers.add(observer); }
    private void notifyObservers() { for (IMapObserver o : observers) o.mapChanged(this); }

    public Map<Vector2d, List<Animal>> getAnimals() { return Collections.unmodifiableMap(animals); }
    public Map<Vector2d, Grass> getGrasses() { return Collections.unmodifiableMap(grasses); }
    public SimulationConfig getConfig() { return config; }
    public IMapTopology getTopology() { return topology; }

    // Statystyki
    public int getAnimalCount() { return statsCalculator.getAnimalCount(animals); }
    public int getGrassCount() { return grasses.size(); }
    public int getFreeFieldsCount() { return statsCalculator.getFreeFieldsCount(this); }
    public double getAverageEnergy() { return statsCalculator.getAverageEnergy(animals); }
    public double getAverageLifeSpan() { return statistics.getAverageLifeSpan(); }
    public double getAverageChildrenCount() { return statsCalculator.getAverageChildrenCount(animals); }
    public String getMostPopularGenotype() { return statsCalculator.getMostPopularGenotype(animals); }
    //  Implementacja Prawa Demeter
    public int getWidth() { return config.width(); }
    public int getHeight() { return config.height(); }
    public int getJungleRatio() { return config.jungleRatio(); }
    public int getDailyPlantsGrow() { return config.dailyPlantsGrow(); }
    public int getStartEnergy() { return config.startEnergy(); }
}