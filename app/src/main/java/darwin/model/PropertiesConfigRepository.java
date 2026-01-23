package darwin.model;

import darwin.world.SimulationConfig;
import java.io.*;
import java.util.Properties;

public class PropertiesConfigRepository implements IConfigRepository {

    // Używamy stałych, aby uniknąć literówek w kluczach pliku
    private static final String WIDTH = "width";
    private static final String HEIGHT = "height";
    private static final String START_ENERGY = "startEnergy";
    private static final String MOVE_ENERGY = "moveEnergy";
    private static final String PLANT_ENERGY = "plantEnergy";
    private static final String JUNGLE_RATIO = "jungleRatio";
    private static final String INITIAL_ANIMALS = "initialAnimals";
    private static final String INITIAL_PLANTS = "initialPlants";
    private static final String DAILY_PLANTS = "dailyPlantsGrow";
    private static final String REPRODUCTION_ENERGY = "reproductionEnergy";
    private static final String REPRODUCTION_COST = "reproductionCost";
    private static final String MIN_MUTATIONS = "minMutations";
    private static final String MAX_MUTATIONS = "maxMutations";
    private static final String GENOME_LENGTH = "genomeLength";
    private static final String IS_FOMO = "isFomoVariant";
    private static final String FOMO_RADIUS = "fomoRadius";
    private static final String FOMO_THRESHOLD = "fomoThreshold";
    private static final String FOMO_MAX_DIST = "fomoMaxDistance";

    @Override
    public void save(SimulationConfig config, File file) throws IOException {
        Properties props = new Properties();

        props.setProperty(WIDTH, String.valueOf(config.width()));
        props.setProperty(HEIGHT, String.valueOf(config.height()));
        props.setProperty(START_ENERGY, String.valueOf(config.startEnergy()));
        props.setProperty(MOVE_ENERGY, String.valueOf(config.moveEnergy()));
        props.setProperty(PLANT_ENERGY, String.valueOf(config.plantEnergy()));
        props.setProperty(JUNGLE_RATIO, String.valueOf(config.jungleRatio()));
        props.setProperty(INITIAL_ANIMALS, String.valueOf(config.initialAnimals()));
        props.setProperty(INITIAL_PLANTS, String.valueOf(config.initialPlants()));
        props.setProperty(DAILY_PLANTS, String.valueOf(config.dailyPlantsGrow()));
        props.setProperty(REPRODUCTION_ENERGY, String.valueOf(config.reproductionEnergy()));
        props.setProperty(REPRODUCTION_COST, String.valueOf(config.reproductionCost()));
        props.setProperty(MIN_MUTATIONS, String.valueOf(config.minMutations()));
        props.setProperty(MAX_MUTATIONS, String.valueOf(config.maxMutations()));
        props.setProperty(GENOME_LENGTH, String.valueOf(config.genomeLength()));
        props.setProperty(IS_FOMO, String.valueOf(config.isFomoVariant()));
        props.setProperty(FOMO_RADIUS, String.valueOf(config.fomoRadius()));
        props.setProperty(FOMO_THRESHOLD, String.valueOf(config.fomoThreshold()));
        props.setProperty(FOMO_MAX_DIST, String.valueOf(config.fomoMaxDistance()));

        try (FileOutputStream out = new FileOutputStream(file)) {
            props.store(out, "Darwin World Configuration");
        }
    }

    @Override
    public SimulationConfig load(File file) throws IOException {
        Properties props = new Properties();
        try (FileInputStream in = new FileInputStream(file)) {
            props.load(in);
        }

        // Builder zajmie się walidacją danych po wczytaniu
        return SimulationConfig.builder()
                .width(parseInt(props, WIDTH, 100))
                .height(parseInt(props, HEIGHT, 100))
                .startEnergy(parseInt(props, START_ENERGY, 30))
                .moveEnergy(parseInt(props, MOVE_ENERGY, 2))
                .plantEnergy(parseInt(props, PLANT_ENERGY, 10))
                .jungleRatio(parseInt(props, JUNGLE_RATIO, 20))
                .initialAnimals(parseInt(props, INITIAL_ANIMALS, 15))
                .initialPlants(parseInt(props, INITIAL_PLANTS, 250))
                .dailyPlantsGrow(parseInt(props, DAILY_PLANTS, 50))
                .reproductionEnergy(parseInt(props, REPRODUCTION_ENERGY, 50))
                .reproductionCost(parseInt(props, REPRODUCTION_COST, 10))
                .minMutations(parseInt(props, MIN_MUTATIONS, 0))
                .maxMutations(parseInt(props, MAX_MUTATIONS, 5))
                .genomeLength(parseInt(props, GENOME_LENGTH, 5))
                .isFomoVariant(Boolean.parseBoolean(props.getProperty(IS_FOMO, "false")))
                .fomoRadius(parseInt(props, FOMO_RADIUS, 5))
                .fomoThreshold(parseInt(props, FOMO_THRESHOLD, 5))
                .fomoMaxDistance(parseInt(props, FOMO_MAX_DIST, 10))
                .build();
    }

    // Pomocnicza metoda do bezpiecznego parsowania z wartością domyślną
    private int parseInt(Properties props, String key, int defaultValue) {
        String value = props.getProperty(key);
        if (value == null) return defaultValue;
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}