package darwin.model;

import darwin.world.SimulationConfig;
import java.util.LinkedHashMap;
import java.util.Map;

public class PresetRegistry {

    public Map<String, SimulationConfig> getAvailablePresets() {
        // LinkedHashMap zachowuje kolejność dodawania elementów
        Map<String, SimulationConfig> presets = new LinkedHashMap<>();

        presets.put("Mała mapa ", SimulationConfig.builder()
                .width(20).height(20)
                .initialAnimals(15).initialPlants(20).dailyPlantsGrow(3)
                .startEnergy(50).build());

        presets.put("Standardowa mapa", SimulationConfig.builder()
                .width(50).height(50)
                .initialAnimals(100).initialPlants(100).dailyPlantsGrow(10)
                .build());

        presets.put("Wymagająca mapa", SimulationConfig.builder()
                .width(150).height(150)
                .initialAnimals(400).initialPlants(400).dailyPlantsGrow(50)
                .startEnergy(40)
                .jungleRatio(30).build());

        presets.put("Trudne warunki", SimulationConfig.builder()
                .width(40).height(40)
                .plantEnergy(5) // Mało energii z trawy
                .moveEnergy(5)  // Drogi ruch
                .dailyPlantsGrow(5)
                .build());

        presets.put("Wariant FOMO", SimulationConfig.builder()
                .width(30).height(30)
                .isFomoVariant(true)
                .fomoRadius(5).fomoThreshold(3).dailyPlantsGrow(8)
                .build());

        return presets;
    }
}