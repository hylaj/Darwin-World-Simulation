package darwin.world;

import darwin.model.Animal;
import darwin.model.Grass;
import darwin.model.Vector2d;
import darwin.world.DarwinMap;

import java.util.List;

public class ConsoleMapDisplay {
    private static final String EMPTY_CELL = " ";
    private static final String FRAME_SEGMENT = "-";
    private static final String CELL_SEGMENT = "|";
    private final DarwinMap map;

    public ConsoleMapDisplay(DarwinMap map) {
        this.map = map;
    }

    public void printMap() {
        Vector2d lowerLeft = new Vector2d(0, 0);
        Vector2d upperRight = new Vector2d(map.getConfig().width() - 1, map.getConfig().height() - 1);
        System.out.println(draw(lowerLeft, upperRight));
    }

    public String draw(Vector2d lowerLeft, Vector2d upperRight) {
        StringBuilder builder = new StringBuilder();
        for (int i = upperRight.getY() + 1; i >= lowerLeft.getY() - 1; i--) {
            if (i == upperRight.getY() + 1) {
                builder.append(drawHeader(lowerLeft, upperRight));
            }
            builder.append(String.format("%3d: ", i));
            for (int j = lowerLeft.getX(); j <= upperRight.getX() + 1; j++) {
                if (i < lowerLeft.getY() || i > upperRight.getY()) {
                    builder.append(drawFrame(j <= upperRight.getX()));
                } else {
                    builder.append(CELL_SEGMENT);
                    if (j <= upperRight.getX()) {
                        builder.append(drawObject(new Vector2d(j, i)));
                    }
                }
            }
            builder.append(System.lineSeparator());
        }
        return builder.toString();
    }

    private String drawFrame(boolean innerSegment) {
        if (innerSegment) {
            return FRAME_SEGMENT + FRAME_SEGMENT;
        } else {
            return FRAME_SEGMENT;
        }
    }

    private String drawHeader(Vector2d lowerLeft, Vector2d upperRight) {
        StringBuilder builder = new StringBuilder();
        builder.append(" y\\x ");
        for (int j = lowerLeft.getX(); j < upperRight.getX() + 1; j++) {
            builder.append(String.format("%2d", j));
        }
        builder.append(System.lineSeparator());
        return builder.toString();
    }

    private String drawObject(Vector2d currentPosition) {
        // 1. Sprawdzamy czy są zwierzęta (mają priorytet wyświetlania)
        List<Animal> animals = map.objectAt(currentPosition);
        if (!animals.isEmpty()) {
            // Wyświetlamy najsilniejszego lub po prostu pierwszego
            return animals.get(0).toString();
        }

        // 2. Jeśli nie ma zwierząt, sprawdzamy trawę
        Grass grass = map.getGrasses().get(currentPosition);
        if (grass != null) {
            return grass.toString();
        }

        // 3. Pusto
        return EMPTY_CELL;
    }
}