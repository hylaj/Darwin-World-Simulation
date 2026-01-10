package darwin.behaviour;

import darwin.model.Animal;
import darwin.model.Vector2d;
import darwin.world.DarwinMap;

public interface IMoveStrategy {

    Vector2d decideNextPosition(Animal animal, DarwinMap map);

    default boolean isDistracted() {
        return false;
    }
}
