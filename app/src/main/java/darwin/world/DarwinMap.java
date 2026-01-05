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

    public DarwinMap(SimulationConfig config) {
        this.config = config;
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
        notifyObservers();
    }

    public boolean isOccupied(Vector2d position) {
        return animals.containsKey(position) && !animals.get(position).isEmpty();
    }

    public List<Animal> objectAt(Vector2d position) {
        // Zwraca pustą listę zamiast null, jeśli pole jest puste
        return animals.getOrDefault(position, Collections.emptyList());
    }

    // metoda zamieniona na normalizePosition() i canMoveTo() - CZY POTRZEBNA correctPosition?
    // Metoda sprawdza czy zwierzę nie wyszło poza świat i koryguje pozycję.
    public Vector2d correctPosition(Vector2d potentialPosition, Animal animal) {
        int width = config.width();
        int height = config.height();
        int x = potentialPosition.getX();
        int y = potentialPosition.getY();

        //obsługa biegunów
        if (y >= height || y < 0) {
            // Zwierzę zostaje na starym Y
            // I musi się obrócić o 180 stopni
            animal.setOrientation(animal.getOrientation().opposite());
            return animal.getPosition();
        }

        //obsługa zawijania
        if (x >= width) {
            x = 0; // Wyszło z prawej -> wchodzi z lewej
        } else if (x < 0) {
            x = width - 1; // Wyszło z lewej -> wchodzi z prawej
        }
        return new Vector2d(x, y);
    }


    public void removeDeadAnimals() {
        // TODO
    }

    public void consumption() {
        // TODO
    }

    public void reproduction() {
        // TODO
    }

    public void growGrass() {
        // TODO
    }

    public List<Animal> getAnimalsInRadius(Vector2d center, int radius) {
        // TODO
        return new ArrayList<>();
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
}