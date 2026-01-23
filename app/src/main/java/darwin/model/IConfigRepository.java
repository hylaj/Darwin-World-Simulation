package darwin.model;

import darwin.world.SimulationConfig;
import java.io.File;
import java.io.IOException;

public interface IConfigRepository {
    void save(SimulationConfig config, File file) throws IOException;
    SimulationConfig load(File file) throws IOException;
}