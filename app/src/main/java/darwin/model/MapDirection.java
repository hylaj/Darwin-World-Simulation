package darwin.model;
import java.util.Random;

public enum MapDirection {
    // (Nazwa, Wektor)
    NORTH     ("Północ",            new Vector2d(0, 1)),
    NORTHEAST ("Północny Wschód",   new Vector2d(1, 1)),
    EAST      ("Wschód",            new Vector2d(1, 0)),
    SOUTHEAST ("Południowy Wschód", new Vector2d(1, -1)),
    SOUTH     ("Południe",          new Vector2d(0, -1)),
    SOUTHWEST ("Południowy Zachód", new Vector2d(-1, -1)),
    WEST      ("Zachód",            new Vector2d(-1, 0)),
    NORTHWEST ("Północny Zachód",   new Vector2d(-1, 1));

    private final String translation;
    private final Vector2d unitVector;

    private static final MapDirection[] VALUES = values(); //tablica obiektów
    private static final Random RANDOM = new Random(); // generator losowy do metody random()

    MapDirection(String translation, Vector2d unitVector) {
        this.translation = translation;
        this.unitVector = unitVector;
    }

    @Override
    public String toString() {
        return translation;
    }

    public Vector2d toUnitVector() {
        return unitVector;
    }

    //(obecny_indeks + 1) modulo liczba_kierunków
    public MapDirection next(){
        return VALUES[(this.ordinal() + 1) % VALUES.length];
    }

    public MapDirection previous() {
        return VALUES[(this.ordinal() + VALUES.length - 1) % VALUES.length];
    }

   /* Metoda służąca do losowania początkowej orientacji zwierzęcia przy jego narodzinach */
    public static MapDirection random() {
        MapDirection[] directions = values();
        return directions[RANDOM.nextInt(directions.length)];
    }

}

