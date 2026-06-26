package core;

public class Entity {
    private Position pos;

    public Entity(Position start) {
        pos = start;
    }

    public Position getPos() {
        return pos;
    }

    public void setPos(Position newPos) {
        pos = newPos;
    }
}
