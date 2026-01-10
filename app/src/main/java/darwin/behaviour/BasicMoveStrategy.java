package darwin.behaviour;


import darwin.model.Animal;
import darwin.model.Vector2d;
import darwin.world.DarwinMap;

public class BasicMoveStrategy extends AbstractMoveStrategy implements IMoveStrategy {

    @Override
    public Vector2d decideNextPosition(Animal animal, DarwinMap map) {


        int rotation = animal.getGenotype().nextGene();
        animal.rotate(rotation); //obracamy zwierzę

        Vector2d unitVector = animal.getOrientation().toUnitVector();
        Vector2d desiredPosition = animal.getPosition().add(unitVector); //pozycja, na którą zwierze chce wejść

        return handleMapBoundaries(animal, desiredPosition, map);

    }

}
