package darwin.model;

public interface IPositionChangeObserver {
    /**
     * Metoda wywoływana przez zwierzę (Animal), gdy zmieni ono swoją pozycję.
     * Służy do tego, aby Mapa (DarwinMap) mogła zaktualizować położenie zwierzęcia w HashMapie.
     *
     * @param animal - zwierzę, które się przemieściło
     * @param oldPosition - poprzednia pozycja
     * @param newPosition - nowa pozycja
     */
    void positionChanged(Animal animal, Vector2d oldPosition, Vector2d newPosition);
}
