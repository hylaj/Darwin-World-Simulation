package darwin.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GenotypeTest {

    // Test sprawdza czy genotyp o zadanej długości faktycznie taką ma i czy geny są w zakresie 0-7
    @Test
    void testGenotypeConstruction() {
        // Given
        int size = 10;

        // When
        Genotype genotype = new Genotype(size);
        int[] genes = genotype.getGenes();

        // Then
        assertEquals(size, genes.length);
        for (int gene : genes) {
            assertTrue(gene >= 0 && gene <= 7, "Gen musi być wartością 0-7");
        }
    }

    // Test sprawdza czy metoda nextGene przesuwa indeks i zapętla się po dojściu do końca
    @Test
    void testNextGeneCycle() {
        // Given - mały genotyp
        Genotype g = new Genotype(2);
        int[] genes = g.getGenes();
        int startIndex = g.getCurrentGeneIndex();

        // When & Then
        // Pobieramy gen. Powinien to być genes[startIndex]
        assertEquals(genes[startIndex], g.nextGene());

        // Pobieramy kolejny. Powinien to być genes[(startIndex + 1) % 2]
        assertEquals(genes[(startIndex + 1) % 2], g.nextGene());

        // Pobieramy kolejny. Powinno wrócić do początku
        assertEquals(genes[startIndex], g.nextGene());
    }
}