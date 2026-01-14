package darwin.world;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class CsvStatisticsWriter implements IMapObserver {

    private final String filePath;

    public CsvStatisticsWriter(int simulationId) throws IOException {
        File statsDir = new File("stats");

        if (!statsDir.exists()) {
            if (!statsDir.mkdir()) {
                throw new IOException("Nie udało się utworzyć katalogu 'stats'.");
            }
        }

        // generowanie nazwy pliku
        String timeStamp = new SimpleDateFormat("yyyyMMdd-HHmmss").format(new Date());
        String fileName = "stats-" + timeStamp + "-sim" + simulationId + ".csv";

        File csvFile = new File(statsDir, fileName);
        this.filePath = csvFile.getPath();

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, true))) {
            writer.write("Animals;Plants;FreeFields;AvgEnergy;AvgLifeSpan;AvgChildren\n");
            System.out.println("Utworzono plik statystyk: " + filePath);
        } catch (IOException e) {
            System.err.println("Błąd tworzenia pliku CSV: " + e.getMessage());
        }
    }

    @Override
    public void mapChanged(DarwinMap map) {
        String line = String.format("%d;%d;%d;%.2f;%.2f;%.2f\n",
                map.getAnimalCount(),
                map.getGrassCount(),
                map.getFreeFieldsCount(),
                map.getAverageEnergy(),
                map.getAverageLifeSpan(),
                map.getAverageChildrenCount()
        ).replace(',', '.');

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, true))) {
            writer.write(line);
        } catch (IOException e) {
            System.err.println("Błąd zapisu statystyk: " + e.getMessage());
        }
    }
}