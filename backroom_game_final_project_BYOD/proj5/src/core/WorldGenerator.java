package core;

import tileengine.TETile;
import tileengine.Tileset;

import java.util.*;

import static java.lang.Math.abs;

public class WorldGenerator {
    private TETile[][] generatedWorld;
    private int width, height;
    private long seed;
    private List<Room> rooms;
    private Map<Position, Position> teleportMap;
    private Random random;

    public WorldGenerator(long seed, int width, int height) {
        // fill this in
        // I think it's SeedParser.parseSeed(input), input is provided seed on website
        this.width = width;
        this.height = height;
        this.seed = seed;
        this.random = new Random(seed);
        generatedWorld = new TETile[width][height];
        rooms = new ArrayList<>();
    }

    public TETile[][] generate() {
        initialize();
        addRooms();
        connectRooms();
        buildWalls();
        return generatedWorld;
    }

    private void initialize() {
        for (int i = 0; i < generatedWorld.length; i++) {
            for (int j = 0; j < generatedWorld[i].length; j++) {
                generatedWorld[i][j] = Tileset.NOTHING;
            }
        }
    }

    private void buildWalls() {
        for (int x = 1; x < width - 1; x++) {
            for (int y = 1; y < height - 1; y++) {
                if (generatedWorld[x][y] == Tileset.FLOOR) {
                    wallsAroundFloor(x,y);
                };
            }
        }
    }

    private void wallsAroundFloor(int x, int y) {
        buildWallinEmpty(x - 1, y);
        buildWallinEmpty(x + 1, y);
        buildWallinEmpty(x, y - 1);
        buildWallinEmpty(x, y + 1);

        buildWallinEmpty(x - 1, y - 1);
        buildWallinEmpty(x - 1, y + 1);
        buildWallinEmpty(x + 1, y - 1);
        buildWallinEmpty(x + 1, y + 1);
    }

    private void buildWallinEmpty(int x, int y) {
        if (generatedWorld[x][y] == Tileset.NOTHING) {
            generatedWorld[x][y] = Tileset.WALL;
        }
    }
    private void createXHallway(int xI, int xF, int y) {
        int leftHorizontal = xI;
        int rightHorizontal = xF;

        if (xI > xF) {
            leftHorizontal = xF;
            rightHorizontal = xI;
        }
        for (int x = leftHorizontal; x <= rightHorizontal; x++) {
            generatedWorld[x][y] = Tileset.FLOOR;
        }
    }
    private void createYHallway(int yI, int yF, int x) {
        int bottomY = yI;
        int topY = yF;

        if (yI > yF) {
            bottomY = yF;
            topY = yI;
        }
        for (int y = bottomY; y <= topY; y++) {
            generatedWorld[x][y] = Tileset.FLOOR;
        }
    }
    private void connect(Room a, Room b) {
        Position aTile = a.getHallwayTile();
        Position bTile = b.getHallwayTile();

        int aX = aTile.getX();
        int aY = aTile.getY();
        int bX = bTile.getX();
        int bY = bTile.getY();

        boolean randomFirst = random.nextBoolean();

        if (randomFirst) {
            createXHallway(aX, bX, aY);
            createYHallway(aY, bY, bX);
        } else {
            createYHallway(aY, bY, aX);
            createXHallway(aX, bX, bY);
        }
    }

    private void connectRooms() {
        Collections.sort(rooms, new Comparator<Room>() {
            @Override
            public int compare(Room firstRoom, Room secondRoom) {
                return firstRoom.getCenterX() - secondRoom.getCenterX();
            }
        }); //used codeAcademy on how to use Collection.sort:
        //https://www.codecademy.com/resources/docs/java/collections/sort
        for (int i = 0; i < rooms.size() - 1; i++) {
            Room currentRoom = rooms.get(i);
            Room nextRoom = rooms.get(i + 1);
            connect(currentRoom, nextRoom);
        }
    }
    private boolean tooCloseRoom(Room a, Room b) {
        int gap = 3;

        if (a.right() < b.left() - gap) {
            return false;
        }

        if (a.left() > b.right() + gap) {
            return false;
        }

        if(a.top() < b.bottom()-gap) {
            return false;
        }
        if (a.bottom() > b.top() + gap) {
            return false;
        }

        return true;
    }
    private boolean roomAble(Room candidate) {
        if (candidate.left() < 1) {
            return false;
        }
        if (candidate.right() > width -2) {
            return false;
        }
        if (candidate.bottom() < 1) {
            return false;
        }
        if (candidate.top() > height - 2) {
            return false;
        }

        for (Room r : rooms) {
            if (tooCloseRoom(candidate, r)) {return false;}
        }
        return true;
    }

    private boolean roomOverlap(Room oldRoom, Room newRoom) {
        for (Position np : newRoom.getFloorTiles()) {
            if (oldRoom.isInsideRoom(np)) {
                return true;
            }
        }
        return false;
    }
    private void addRooms() {

        int numberOfRooms = random.nextInt(10) + 20;
        int attempts = numberOfRooms * 10;
        for (int i = 0; i < attempts; i++) {
            if (rooms.size() == numberOfRooms) {break;}
            int x = random.nextInt((width - 13)) + 7; // Used LLM to search syntax for bounding random
            int y = random.nextInt(height - 13) + 7;
            int roomWidth = random.nextInt(6) + 7;
            int roomHeight = random.nextInt(6) + 7;

            Room current = new Room(x, y, roomWidth, roomHeight);
            Room overlappedRoom = null;
            int numOverlap = 0;

            for (Room existingRoom : rooms) {
                if (roomOverlap(existingRoom, current)) {
                    overlappedRoom = existingRoom;
                    numOverlap += 1;
                }
            }

            if (numOverlap == 1) {
                if (mergedRoom(overlappedRoom, current)) {
                    overlappedRoom.addTiles(current.getFloorTiles());
                }
            } else if (numOverlap == 0 && roomAble(current)) {
                rooms.add(current);
            }

        }

        for (Room r : rooms) {
            for (Position p : r.getFloorTiles()) {
                generatedWorld[p.getX()][p.getY()] = Tileset.FLOOR;
            }
        }
    }

    private boolean mergedRoom(Room overlappedRoom, Room candidate) {
        Room mergedRoom = new Room(0, 0, 1, 1);
        mergedRoom.getFloorTiles().clear();

        mergedRoom.addTiles(overlappedRoom.getFloorTiles());
        mergedRoom.addTiles(candidate.getFloorTiles());

        for (Room existingRoom : rooms) {
            if (existingRoom == overlappedRoom) {
                continue;
            }

            if (tooCloseRoom(mergedRoom, existingRoom)) {
                return false;
            }
        }

        return true;
    }

    public Position getPlayerStartingPosition() {
        return rooms.get(0).getCenter();
    }

}
