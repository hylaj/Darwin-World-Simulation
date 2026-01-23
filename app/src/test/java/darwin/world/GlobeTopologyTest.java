package darwin.world;

import darwin.model.Vector2d;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GlobeTopologyTest {

    @Test
    void testWrappingX() {
        // Given
        GlobeTopology topology = new GlobeTopology(10, 10);

        // When
        Vector2d rightOverflow = new Vector2d(10, 5);
        Vector2d normalizedRight = topology.normalizePosition(rightOverflow);

        Vector2d leftOverflow = new Vector2d(-1, 5);
        Vector2d normalizedLeft = topology.normalizePosition(leftOverflow);

        // Then
        assertEquals(new Vector2d(0, 5), normalizedRight, "Po wyjściu w prawo (x=10) powinnismy być na x=0");

        assertEquals(new Vector2d(9, 5), normalizedLeft, "Po wyjściu w lewo (x=-1) powinnismy być na x=9");
    }

    @Test
    void testPolesBlockingY() {
        GlobeTopology topology = new GlobeTopology(10, 10);

        assertFalse(topology.canMoveTo(new Vector2d(5, -1)), "Nie można wejść poniżej mapy");

        assertFalse(topology.canMoveTo(new Vector2d(5, 10)), "Nie można wejść powyżej mapy");

        assertTrue(topology.canMoveTo(new Vector2d(5, 0)));
        assertTrue(topology.canMoveTo(new Vector2d(5, 9)));
    }
}