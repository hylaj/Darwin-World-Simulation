package darwin.behaviour;

import darwin.model.Animal;
import darwin.model.MapDirection;
import darwin.model.Vector2d;
import darwin.world.DarwinMap;

import java.util.List;

public class FomoMoveStrategy extends AbstractMoveStrategy implements IMoveStrategy {

    private final IMoveStrategy wrappedStrategy;
    private final int fomoRadius;
    private final int fomoThreshold;
    private final int fomoMaxDistance;
    private boolean isActivated = false;



    public FomoMoveStrategy(IMoveStrategy wrappedStrategy, int fomoRadius, int fomoThreshold, int fomoMaxDistance) {
        this.wrappedStrategy = wrappedStrategy;
        this.fomoRadius = fomoRadius;
        this.fomoThreshold = fomoThreshold;
        this.fomoMaxDistance = fomoMaxDistance;
    }

    @Override
    public Vector2d decideNextPosition(Animal animal, DarwinMap map) {
        List<Animal> neighbors = map.getAnimalsInRadius(animal.getPosition(), fomoRadius);
        if (neighbors.size() >= fomoThreshold) {
            // obliczanie środka tłumu
            Vector2d crowdCenter = calculateCrowdCenter(neighbors);
            double distanceToCrowd = crowdCenter.distance(animal.getPosition());

            if (distanceToCrowd <= fomoMaxDistance && distanceToCrowd >0) {
                this.isActivated = true;
                return positionTowardsCrowd(animal, crowdCenter, map);
            }
        }
        this.isActivated = false;
        return wrappedStrategy.decideNextPosition(animal, map);

    }
    @Override
    public boolean isDistracted() {
        return this.isActivated;
    }

    private Vector2d calculateCrowdCenter(List<Animal> neighbors){
        long xSum = 0;
        long ySum = 0;
        for(Animal animal : neighbors){
            xSum += animal.getPosition().getX();
            ySum += animal.getPosition().getY();
        }
        return new Vector2d((int)(xSum/neighbors.size()), (int)(ySum/neighbors.size()));
    }

    private Vector2d positionTowardsCrowd(Animal animal, Vector2d crowdCenter, DarwinMap map){
        Vector2d difference = crowdCenter.subtract(animal.getPosition()); //wektor przesunięcia
        Vector2d moveStep = difference.toUnitVector(); //aktualizacja pozycji o 1 w kierunku tłumu

        MapDirection newOrientation = MapDirection.fromUnitVector(moveStep); //nowy kierunek na podstawie nowej pozycji
        animal.setOrientation(newOrientation);

        Vector2d desiredPosition = animal.getPosition().add(moveStep);

        return handleMapBoundaries(animal, desiredPosition, map);

    }

}
