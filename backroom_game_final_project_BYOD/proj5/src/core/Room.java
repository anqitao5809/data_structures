package core;

import tileengine.TETile;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Room {
    private Position center;
    private int width, height;
    private Set<Position> floorTiles;

    public Room(int posX, int posY, int width, int height) {
        this.center = new Position(posX, posY);
        this.width = width;
        this.height = height;
        this.floorTiles = new HashSet<>();

        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                floorTiles.add(new Position(center.getX() - width / 2 + i, center.getY() - height / 2 + j));
            }
        }
    }

    public void addTiles(Set<Position> newTiles) {
        floorTiles.addAll(newTiles);
    }

    public boolean isInsideRoom(Position p) {
        return floorTiles.contains(p);
    }

    public Set<Position> getFloorTiles() { return floorTiles; }

    public Position getCenter() { return center; }
    public int getCenterX() {return (left() + right()) / 2;}
    public int getCenterY() {return (bottom() + top()) / 2;}
    public int left() {
        int leftMost = Integer.MAX_VALUE;
        for (Position p : floorTiles) {
            if (p.getX() < leftMost) {
                leftMost = p.getX();
            }
        }
        return leftMost;
    }

    public int right() {
        int rightMost = Integer.MIN_VALUE;
        for (Position p : floorTiles) {
            if (p.getX() > rightMost) {
                rightMost = p.getX();
            }
        }

        return rightMost;

    }

    public int bottom() {
        int lowest = Integer.MAX_VALUE;
        for (Position p : floorTiles) {
            if (p.getY() < lowest) {
                lowest = p.getY();
            }
        }
        return lowest;
    }

    public int top() {
        int highest = Integer.MIN_VALUE;
        for (Position p : floorTiles) {
            if (p.getY() > highest) {
                highest = p.getY();
            }
        }
        return highest;
    }
    public int getWidth() {return width;}

    public int getHeight() {return height;}
//    private boolean isNeighborOfRoom(Position p) {
//        return isInsideRoom(new Position(p.getX()-1, p.getY())) ||
//                isInsideRoom(new Position(p.getX(), p.getY()-1)) ||
//                isInsideRoom(new Position(p.getX()+1, p.getY())) ||
//                isInsideRoom(new Position(p.getX(), p.getY()+1));
//
//    }
    public Position getHallwayTile() {
        int middleX = getCenterX();
        int middleY = getCenterY();

        Position bestTile = null;
        int bestDistance = Integer.MAX_VALUE;

        for (Position p : floorTiles) {
            int distance = Math.abs(p.getX() - middleX) + Math.abs(p.getY() - middleY);

            if (distance < bestDistance) {
                bestDistance = distance;
                bestTile = p;
            }
        }

        return bestTile;
    }
}