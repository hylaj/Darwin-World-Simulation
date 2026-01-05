package darwin.model;

import darwin.world.DarwinMap;
import darwin.world.SimulationConfig;

public class Animal implements Comparable<Animal>, IMapElement{

    private final SimulationConfig config;

    private int energy;
    private int age = 0;
    private int childrenCount =0;
    private final Genotype genotype;
    private Vector2d position;
    private MapDirection orientation;
    //private IMoveStrategy moveStrategy;
    //private List<IPositionChangeObserver> observers;



    //konstruktor dla pierwszych zwierząt
    Animal(Vector2d position, SimulationConfig config){
        this.config = config;
        this.energy = 15; // DOCELOWO - parametr z config, np. confing.energy
        this.position = position;
        this.genotype = new Genotype(10); //DOCELOWO - wartosc z config (new Genotype(config.GenomeLength))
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
                0,5
        ); // DOCELOWO minMutations i maxMutations mają być wzięte z config

        this.orientation = MapDirection.random();
    }

    //DOCELOWO energyAmount ma być wzięte z config
    public void eat(int energyAmount){
        this.energy += energyAmount;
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
        int rotation = genotype.nextGene();
        this.orientation = this.orientation.rotate(rotation); //obracamy zwierzę

        Vector2d unitVector = this.orientation.toUnitVector();
        Vector2d desiredPosition = this.position.add(unitVector); //pozycja, na którą zwierze chce wejść

        // UZUPEŁNIĆ - sprawdzenie czy zwierze nie wychodzi poza granice mapy
        //W domyślnym wariancie projektu mapa działa jak kula ziemska, tzn. po dotarciu do lewej krawędzi mapy,
        // zwierzak wychodzi z prawej strony. Po dotarciu do jednego z biegunów (północnego lub południowego)
        // odbija się od nich, zmieniając zwrot swojego wektora ruchu na przeciwny.
        Vector2d newPosition = desiredPosition; // UZUPEŁNIĆ - napisać logike jeśli zwierze wyszlo poza mape

        this.position = newPosition;

        //UZUPEŁNIĆ - powiadomienie obserwatorów


        this.energy -= 1; // UZUPEŁNIĆ - energia tracona przez zwierzaka na koniec dnia jest zapisana w config


    }

    public Animal reproduce(Animal partner) {
        int energyCost = 3; //DOCELOWO - wartosc z config (energia rodziców zużywana by stworzyć potomka)
                            // np.   int energyCost = config.getReproductionCost();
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
    //public void addObserver(IPositionChangeObserver obs){}
    //public void setStrategy(IMoveStrategy strategy){}


    // gettery i settery
    // Ppotrzebne dla DarwinMap do obsługi granic i rysowania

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
}
