package darwin.world;

import darwin.model.Vector2d;

public interface IMapTopology {
    boolean canMoveTo(Vector2d position);
    Vector2d normalizePosition(Vector2d position);
}