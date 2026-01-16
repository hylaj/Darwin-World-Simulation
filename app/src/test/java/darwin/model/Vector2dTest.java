package darwin.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class Vector2dTest {

    // Test sprawdza, czy metoda equals poprawnie porównuje dwa wektory o tych samych współrzędnych
    @Test
    void testEqualsSameCoordinates() {
        // Given - dwa wektory z tymi samymi wartościami
        Vector2d v1 = new Vector2d(1, 2);
        Vector2d v2 = new Vector2d(1, 2);

        // When - porównujemy je
        boolean result = v1.equals(v2);

        // Then - powinny być równe
        assertTrue(result);
    }

    // Test sprawdza, czy metoda precedes zwraca true, gdy jeden wektor jest "mniejszy" lub równy drugiemu (lewy dolny róg)
    @Test
    void testPrecedesTrue() {
        // Given - wektor v1 jest "wcześniej" (mniejsze x i y) niż v2
        Vector2d v1 = new Vector2d(1, 1);
        Vector2d v2 = new Vector2d(2, 2);

        // When
        boolean result = v1.precedes(v2);

        // Then
        assertTrue(result);
    }

    // Test sprawdza przypadek graniczny: precedes dla tego samego punktu powinno dać true
    @Test
    void testPrecedesSamePoint() {
        // Given
        Vector2d v1 = new Vector2d(1, 1);
        Vector2d v2 = new Vector2d(1, 1);

        // When
        boolean result = v1.precedes(v2);

        // Then
        assertTrue(result);
    }

    // Test sprawdza przypadek, gdy jeden wymiar pasuje, a drugi nie (precedes powinno zwrócić false)
    @Test
    void testPrecedesFalseMixed() {
        // Given - x się zgadza (1 <= 2), ale y nie (5 > 2)
        Vector2d v1 = new Vector2d(1, 5);
        Vector2d v2 = new Vector2d(2, 2);

        // When
        boolean result = v1.precedes(v2);

        // Then
        assertFalse(result);
    }

    // Test sprawdza obliczanie górnego prawego rogu z dwóch wektorów (boundary box)
    @Test
    void testUpperRight() {
        // Given
        Vector2d v1 = new Vector2d(1, 5);
        Vector2d v2 = new Vector2d(4, 2);

        // When - szukamy wektora, który ma max X i max Y z obu
        Vector2d result = v1.upperRight(v2);

        // Then - powinno wyjść (4, 5)
        assertEquals(new Vector2d(4, 5), result);
    }

    // Test sprawdza konwersję wektora na wektor jednostkowy (ważne dla ruchu)
    // Sprawdzamy wszystkie ćwiartki układu współrzędnych
    @Test
    void testToUnitVector() {
        // Given
        Vector2d positive = new Vector2d(10, 5);
        Vector2d negative = new Vector2d(-5, -5);
        Vector2d mixed = new Vector2d(-2, 10);
        Vector2d zero = new Vector2d(0, 0);

        // When & Then
        assertEquals(new Vector2d(1, 1), positive.toUnitVector());
        assertEquals(new Vector2d(-1, -1), negative.toUnitVector());
        assertEquals(new Vector2d(-1, 1), mixed.toUnitVector());
        assertEquals(new Vector2d(0, 0), zero.toUnitVector());
    }
}