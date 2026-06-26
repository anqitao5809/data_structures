package core;

public class Position {
    private int x, y;

    public Position(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int hashCode() {
        return 31 * x + y;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        } else if (o == null) {
            return false;
        }
        Position pos = (Position) o;
        return pos.x == this.x && pos.y == this.y;
        // used Stackoverflow for reference how to override methods
        //https://stackoverflow.com/questions/8180430/how-to-override-equals-method-in-java
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

}
