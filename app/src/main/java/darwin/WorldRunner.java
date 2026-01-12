package darwin;

import darwin.model.Vector2d;
import darwin.world.ConsoleMapDisplay;
import darwin.world.DarwinMap;
import darwin.world.IMapObserver;
import darwin.world.SimulationConfig;
import darwin.world.SimulationEngine;

public class WorldRunner {
    public static void main(String[] args) {
        SimulationConfig config = new SimulationConfig(
                10, 10,       // width, height
                10,           // startEnergy
                1,            // moveEnergy
                5,            // plantEnergy
                20,           // jungleRatio
                30,            // initialAnimals
                5,            // initialPlants
                10,           // reproductionEnergy
                5,            // reproductionCost
                0, 5,         // mutations
                5,            // genomeLength
                true,         // isFomoVariant
                4, 2, 5       // fomo params
        );

        DarwinMap map = new DarwinMap(config);

        ConsoleMapDisplay display = new ConsoleMapDisplay(map);

        map.addObserver(new IMapObserver() {
            @Override
            public void mapChanged(DarwinMap worldMap) {
                System.out.println("\n----- DZIEN SYMULACJI -----");
                display.printMap();
                System.out.println("Zwierzat: " + worldMap.getAnimals().values().stream().mapToInt(java.util.List::size).sum());
                System.out.println("Kep trawy: " + worldMap.getGrasses().size());
            }
        });

        SimulationEngine engine = new SimulationEngine(map);
        
        Thread simulationThread = new Thread(engine);
        simulationThread.start();
    }
}