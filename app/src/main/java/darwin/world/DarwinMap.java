package darwin.world;

import darwin.model.Animal;
import darwin.model.Grass;
import darwin.model.Vector2d;
import java.util.*;

public class DarwinMap {

    private final Map<Vector2d, List<Animal>> animals = new HashMap<>();    // List<Animal> - jedno pole = wiele zwierzat
    private final Map<Vector2d, Grass> grasses = new HashMap<>();
    private final SimulationConfig config;
    private final IMapTopology topology;
    private final IGrassGrowthStrategy grassStrategy;
    private final List<IMapObserver> observers = new ArrayList<>();
    private final Statistics statistics = new Statistics();
    private final MapStatisticsCalculator statsCalculator = new MapStatisticsCalculator();

    public DarwinMap(SimulationConfig config) {
        this.config = config;
        this.topology = new GlobeTopology(config.width(), config.height());
        this.grassStrategy = new JungleGrassStrategy();
        initializeAnimals(new Random());
    }

    private void initializeAnimals(Random random) {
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
        if (topology.canMoveTo(animal.getPosition())) {
            animals.computeIfAbsent(animal.getPosition(), k -> new ArrayList<>()).add(animal); // computeIfAbsent: po kluczem nic nie ma =nowa ArrayList
        }
    }

    public void clearAnimals() {
        animals.clear();
    }

    public List<Animal> getAllAnimals() {
        List<Animal> all = new ArrayList<>();
        for (List<Animal> list : animals.values()) {
            all.addAll(list);
        }
        return all;
    }

    public void removeGrass(Vector2d position) {
        grasses.remove(position);
    }

    public void addGrass(Grass grass) {
        grasses.put(grass.getPosition(), grass);
    }

    public void removeDeadData() {
        List<Animal> deadAnimals = new ArrayList<>();

        animals.values().forEach(list -> { // itearcja po listach zwierząt na każdym polu
            list.stream().filter(Animal::isDead).forEach(deadAnimals::add); // martwe = dodanie do listy (statystyki)
            list.removeIf(Animal::isDead); // usuniecie martwych
        });
        animals.values().removeIf(List::isEmpty); //czyszczenie hashMapy
        statistics.registerDeaths(deadAnimals);
    }

    public List<Animal> getAnimalsAt(Vector2d position) {
        return animals.get(position);
    }

    public Map<Vector2d, List<Animal>> getAnimals() {
        return Collections.unmodifiableMap(animals);
    }

    public Map<Vector2d, Grass> getGrasses() {
        return Collections.unmodifiableMap(grasses);
    }

    public boolean canMoveTo(Vector2d position) {
        return topology.canMoveTo(position);
    }

    public Vector2d normalizePosition(Vector2d position) {
        return topology.normalizePosition(position);
    }

    // szukanie tlumu dla FOMO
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

    public SimulationConfig getConfig() { return config; }
    public IGrassGrowthStrategy getGrassStrategy() { return grassStrategy; }

    public void mapChanged() { notifyObservers(); }
    public void addObserver(IMapObserver observer) { observers.add(observer); }
    private void notifyObservers() { for (IMapObserver o : observers) o.mapChanged(this); }

    // Prawo Demeter
    public int getAnimalCount() { return statsCalculator.getAnimalCount(animals); }
    public int getGrassCount() { return grasses.size(); }
    public int getFreeFieldsCount() { return statsCalculator.getFreeFieldsCount(this); }
    public double getAverageEnergy() { return statsCalculator.getAverageEnergy(animals); }
    public double getAverageLifeSpan() { return statistics.getAverageLifeSpan(); }
    public double getAverageChildrenCount() { return statsCalculator.getAverageChildrenCount(animals); }
    public String getMostPopularGenotype() { return statsCalculator.getMostPopularGenotype(animals); }

    public int getWidth() { return config.width(); }
    public int getHeight() { return config.height(); }
    public int getJungleRatio() { return config.jungleRatio(); }
    public int getDailyPlantsGrow() { return config.dailyPlantsGrow(); }
    public int getStartEnergy() { return config.startEnergy(); }
}