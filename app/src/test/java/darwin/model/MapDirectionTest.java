package darwin.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MapDirectionTest {

    // Test sprawdza obracanie o zadaną liczbę kroków (45 stopni każdy)
    @Test
    void testRotate() {
        // Given
        MapDirection north = MapDirection.NORTH;

        // When
        MapDirection east = north.rotate(2); // 2 * 45 = 90 stopni
        MapDirection south = north.rotate(4); // 180 stopni
        MapDirection northWest = north.rotate(7); // 315 stopni

        // Then
        assertEquals(MapDirection.EAST, east);
        assertEquals(MapDirection.SOUTH, south);
        assertEquals(MapDirection.NORTHWEST, northWest);
    }

    // Test sprawdza czy metoda opposite zwraca przeciwny kierunek
    @Test
    void testOpposite() {
        // Given
        MapDirection west = MapDirection.WEST;

        // When
        MapDirection opposite = west.opposite();

        // Then
        assertEquals(MapDirection.EAST, opposite);
    }

    // Test sprawdza odzyskiwanie kierunku z wektora jednostkowego
    @Test
    void testFromUnitVector() {
        // Given
        Vector2d vectorSouth = new Vector2d(0, -1);

        // When
        MapDirection direction = MapDirection.fromUnitVector(vectorSouth);

        // Then
        assertEquals(MapDirection.SOUTH, direction);
    }
}