package darwin.behaviour;

import darwin.model.Animal;
import darwin.model.Vector2d;
import darwin.world.DarwinMap;

public abstract class AbstractMoveStrategy implements IMoveStrategy {

    protected Vector2d handleMapBoundaries(Animal animal, Vector2d desiredPosition, DarwinMap map) {

        if (map.canMoveTo(desiredPosition)) { //Nie ma bieguna - pytamy mapę o zawijanie kuli ziemskiej (prawo/lewo)
            return map.normalizePosition(desiredPosition);
        } else { //Uderzamy w biegun (Północ/Południe)
            animal.setOrientation(animal.getOrientation().opposite());
            return animal.getPosition();
        }
    }
}