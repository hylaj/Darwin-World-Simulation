package darwin.model;

import darwin.world.DarwinMap;
import darwin.world.SimulationConfig;

import java.util.ArrayList;
import java.util.List;

public class Animal implements Comparable<Animal>, IMapElement{

    private final SimulationConfig config;

    private int energy;
    private int age = 0;
    private int childrenCount =0;
    private final Genotype genotype;
    private Vector2d position;
    private MapDirection orientation;
    private final List<IPositionChangeObserver> observers = new ArrayList<>();
    //private IMoveStrategy moveStrategy;


    //konstruktor dla pierwszych zwierząt
    Animal(Vector2d position, SimulationConfig config){
        this.config = config;
        this.energy = config.startEnergy();
        this.position = position;
        this.genotype = new Genotype(config.genomeLength());
        this.orientation = MapDirection.random();
    }

    //konstruktor dla potomnych zwierząt
    Animal(Animal P1, Animal P2, int energyFromP1, int energyFromP2){
        this.config = P1.config;
        this.position = P1.position;
        this.energy = energyFromP1 + energyFromP2;
        this.genotype = new Genotype(
                P1.genotype,
                P2.genotype,
                P1.energy,
                P2.energy,
                config.minMutations(),config.maxMutations()
        );
        this.orientation = MapDirection.random();
    }

    public void eat(){
        this.energy += config.plantEnergy();
    }

    public boolean isDead(){
        return energy <= 0;
    }


    public int compareTo(Animal other){
        // 1. Priorytet: Energia
        if (this.energy != other.energy) {
            return Integer.compare(this.energy, other.energy);
        }

        // 2. Priorytet: Wiek
        if (this.age != other.age) {
            return Integer.compare(this.age, other.age);
        }

        // 3. Priorytet: Liczba dzieci
        if (this.childrenCount != other.childrenCount) {
            return Integer.compare(this.childrenCount, other.childrenCount);
        }

        return 0; // DO OBSŁUŻENIA w Map- jeżeli powyższe nie pozwala rozstrzygnąć, to wśród remisujących organizmów wybieramy losowo

    }

    public void move(DarwinMap map) {
        Vector2d oldPosition = this.position;

        int rotation = genotype.nextGene();
        this.orientation = this.orientation.rotate(rotation); //obracamy zwierzę

        Vector2d unitVector = this.orientation.toUnitVector();
        Vector2d desiredPosition = this.position.add(unitVector); //pozycja, na którą zwierze chce wejść


        if (map.canMoveTo(desiredPosition)) { //Nie ma bieguna - pytamy mapę o zawijanie kuli ziemskiej (prawo/lewo)
            this.position = map.normalizePosition(desiredPosition);
        } else{ //Uderzamy w biegun (Północ/Południe)
            this.orientation = this.orientation.opposite();
        }

        if (!this.position.equals(oldPosition)){
            positionChanged(oldPosition, this.position);
        }
        this.energy -= config.moveEnergy();
    }

    public Animal reproduce(Animal partner) {
        int energyCost = config.reproductionCost();
        this.subtractEnergy(energyCost);
        partner.subtractEnergy(energyCost);

        Animal child = new Animal(this, partner, energyCost, energyCost);

        this.updateChildrenCount();
        partner.updateChildrenCount();

        return child;
    }

    private void updateChildrenCount() {
        this.childrenCount++;
    }

    private void subtractEnergy(int energyAmountToReproduce) {
        this.energy -= energyAmountToReproduce;
    }

    private void getOlder(){
        this.age++;
    }


    // gettery i settery
    // Potrzebne dla DarwinMap do obsługi granic i rysowania

    public Vector2d getPosition() {
        return position;
    }

    public MapDirection getOrientation() {
        return orientation;
    }

    public void setOrientation(MapDirection orientation) {
        this.orientation = orientation;
    }

    // Mozliwe, że przyda się później
    public int getEnergy() {
        return energy;
    }

    public Genotype getGenotype() {
        return genotype;
    }

    public int getAge() {
        return age;
    }

    public int getChildrenCount() {
        return childrenCount;
    }

    public String getImageResource() {
        return "animal.png";
    }

    public void addObserver(IPositionChangeObserver observer){
        this.observers.add(observer);
    }
    public void removeObserver(IPositionChangeObserver observer){
        this.observers.remove(observer);
    }

    private void positionChanged(Vector2d oldPosition, Vector2d newPosition){
        for (IPositionChangeObserver observer : this.observers) {
            observer.positionChanged(this, oldPosition, newPosition);
        }
    }

    //public void setStrategy(IMoveStrategy strategy){}
}
