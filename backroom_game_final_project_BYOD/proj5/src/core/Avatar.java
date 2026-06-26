package core;

import tileengine.TETile;
import tileengine.Tileset;

public class Avatar {
    private Position playerPos;
    private TETile avatarTile;

    public Avatar(Position startingPos){
        playerPos = startingPos;
        avatarTile = Tileset.AVATAR;
    }

    public Position getPlayerPos() {
        return playerPos;
    }

    public void setPlayerPos(Position newP) {
        playerPos = newP;
    }

    public boolean move(int dx, int dy, TETile[][] world) {
        int newX = playerPos.getX() + dx;
        int newY = playerPos.getY() + dy;

        if (newX < 0 || newX >= world.length) {
            return false;
        }

        if (newY < 0 || newY >= world[0].length) {
            return false;
        }

        if (world[newX][newY].equals(Tileset.WALL)) {
            return false;
        }

        if (world[newX][newY].equals(Tileset.NOTHING)) {
            return false;
        }

        playerPos = new Position(newX, newY);
        return true;
}

}
