package darwin.model;

public record Grass(Vector2d position) implements IMapElement {
    @Override
    public Vector2d getPosition() {
        return position;
    }

    public String getImageResource() {
        return "grass.png";
    }

    @Override
    public String toString() {
        return "*"; // Gwiazdka jako trawa
    }
}