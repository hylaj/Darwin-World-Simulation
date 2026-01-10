package darwin.world;

public class SimulationEngine implements Runnable {

    private final DarwinMap map;
    private volatile boolean running = true;

    public SimulationEngine(DarwinMap map) {
        this.map = map;
    }

    @Override
    public void run() {
        System.out.println("Start symulacji");

        while (running) {
            // usuwanie martwych
            map.removeDeadAnimals();
            // ruch
            map.moveAnimals();
            // jedzenie
            map.consumption();
            // rozmnażanie
            map.reproduction();
            // wzrost trawy
            map.growGrass();

            map.mapChanged();

            try {
                // opoźnienie symulacji
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                System.out.println("Stop");
                break;
            }
        }
    }

    // dla przycisku STOP w GUI
    public void stop() {
        this.running = false;
    }

    // ew. jesli damy pauze w GUI
    public void resume() {
        this.running = true;
    }
}