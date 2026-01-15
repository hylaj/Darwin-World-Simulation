package darwin.world;
import darwin.model.WorldLifeCycle;

public class SimulationEngine implements Runnable {

    private final DarwinMap map;
    private final WorldLifeCycle lifeCycle;
    private volatile boolean running = true;
    private volatile boolean isPaused = false;

    public SimulationEngine(DarwinMap map) {
        this.map = map;
        this.lifeCycle = new WorldLifeCycle();
    }

    @Override
    public void run() {
        System.out.println("Start symulacji");
        try {

            while (running) {
                // Jeśli NIE ma pauzy, wykonujemy logikę
                if (!isPaused) {

                    synchronized (map) {
                        // usuwanie martwych
                        lifeCycle.runRemoveDead(map);
                        // ruch
                        lifeCycle.runMovement(map);
                        // jedzenie
                        lifeCycle.runConsumption(map);
                        // rozmnażanie
                        lifeCycle.runReproduction(map);
                        // wzrost trawy
                        lifeCycle.runGrassGrowth(map);
                    }
                    map.mapChanged();
                }

                Thread.sleep(100);
            }

        } catch (InterruptedException e) {
            System.out.println("Symulacja zatrzymana (przerwano wątek).");

        } catch (Exception e) {
            System.err.println("Awaria symulacji! Wątek został zatrzymany.");
            System.err.println("Powód błędu: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("Koniec symulacji");
    }

        // Metoda dla przycisku w GUI
        public void onPauseClicked() {
            this.isPaused = !this.isPaused;
            System.out.println("Pauza: " + isPaused);
        }

        public void stop() {
            this.running = false;
        }

        public boolean isPaused() {
            return isPaused;
        }
}