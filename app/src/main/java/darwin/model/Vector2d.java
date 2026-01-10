package darwin.model;

import java.util.Objects;
public class Vector2d {
    private final int x;
    private final int y;

    public Vector2d(int x, int y) {
        this.x = x;
        this.y = y;
    }
    public int getX(){
        return x;
    }
    public int getY(){
        return y;
    }
    @Override
    public String toString() {
        return "(%d,%d)".formatted(x, y);
    }
    public boolean precedes(Vector2d other){
        return x <= other.x && y <= other.y;
    }
    public boolean follows(Vector2d other){
        return x >= other.x && y >= other.y;
    }
    public Vector2d add(Vector2d other){
        return new Vector2d(x+other.x, y+other.y);
    }
    public Vector2d subtract(Vector2d other){
        return new Vector2d(x-other.x, y-other.y);
    }
    public Vector2d upperRight(Vector2d other){
        return new Vector2d(Math.max(x, other.x), Math.max(y, other.y));
    }
    public Vector2d lowerLeft(Vector2d other){
        return new Vector2d(Math.min(x, other.x), Math.min(y, other.y));
    }
    public Vector2d opposite(){
        return new Vector2d(-x, -y);
    }
    @Override
    public boolean equals(Object other){
        if (this == other)
            return true;
        if (!(other instanceof Vector2d))
            return false;
        Vector2d that = (Vector2d) other;
        return (x == that.x && y == that.y);
    }
    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }


    // Dodatek dla projektu Darwin World (potrzebne do FOMO)
    public double distance(Vector2d other) {
        return Math.sqrt(Math.pow(this.x - other.x, 2) + Math.pow(this.y - other.y, 2));
    }

    public Vector2d toUnitVector() {
        int xUnit = 0;
        int yUnit = 0;

        // Jeśli x > 0 to 1, jeśli x < 0 to -1, jeśli 0 to 0
        if (this.x > 0) xUnit = 1;
        else if (this.x < 0) xUnit = -1;

        // To samo dla y
        if (this.y > 0) yUnit = 1;
        else if (this.y < 0) yUnit = -1;

        return new Vector2d(xUnit, yUnit);
    }

}