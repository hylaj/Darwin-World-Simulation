package darwin.world;

import darwin.model.Vector2d;

public class GlobeTopology implements IMapTopology {
    private final int width;
    private final int height;

    public GlobeTopology(int width, int height) {
        this.width = width;
        this.height = height;
    }

    @Override
    public boolean canMoveTo(Vector2d position) {
        return position.getY() >= 0 && position.getY() < height;
    }

    @Override
    public Vector2d normalizePosition(Vector2d position) {
        if (position.getY() < 0 || position.getY() >= height) {
            throw new IllegalStateException("Błąd: Zwierzę wyszło poza kulę ziemską. Y=" + position.getY());
        }
        int newX = position.getX();

        if (newX < 0) {
            newX = width - 1; // Przeskok z lewej na prawą
        } else if (newX >= width) {
            newX = 0;         // Przeskok z prawej na lewą
        }

        // Y się nie zmienia, bo ta metoda zakłada, że canMoveTo już przeszło
        return new Vector2d(newX, position.getY());
    }
}