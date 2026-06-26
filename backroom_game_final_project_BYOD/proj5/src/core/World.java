package core;

import tileengine.TETile;
import tileengine.Tileset;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class World {
    private TETile[][] world;
    Map<Position, Position> teleportMap;
    private Avatar player;
    private long seed;
    private ArrayList<Position> keys;
    private ArrayList<Entity> entities;
    private Position exit;
    private int keysCollected;
    private int health;
    private int moveCount;
    private boolean exitUnlocked;
    private Random gameRandom;
    private List<Position> path;


    public World(long seed) {
        WorldGenerator wg = new WorldGenerator(seed, 100, 100);
        world = wg.generate();
        this.player = new Avatar(wg.getPlayerStartingPosition());
        this.seed = seed;
        this.gameRandom = new Random(seed+100);
        this.keys = new ArrayList<>();
        this.entities = new ArrayList<>();
        this.keysCollected = 0;
        this.health = 5;
        this.moveCount = 0;
        this.exitUnlocked = false;
        putKeys();
        placeExit();
        spawnEntities();
        path = null;

    }

    public boolean updatePlayer(int dx, int dy) {
        boolean hasMoved =  player.move(dx, dy, world);

        if (hasMoved) {
            moveCount += 1;
            hasKeyPicked();
            //isExit();
            cookedByEntity();
            updateEntity();
            cookedByEntity();
        }

        return hasMoved;
    }

    private Position randomFloorPosition(){
        while(true) {
            int x = gameRandom.nextInt(world.length);
            int y = gameRandom.nextInt(world[0].length);

            Position p  = new Position(x, y);

            if(world[x][y].equals(Tileset.FLOOR)) {
                return p;
            }
        }
    }

    public static World SaveString(String saveText) {
        String[] sections = saveText.split("\\|");
        //used https://docs.oracle.com/javase/8/docs/api/java/util/regex/Pattern.html to find out how to properly split the data

        String[] saveParts = sections[0].split(",");

        long savedSeed = Long.parseLong(saveParts[0]);
        int playerX = Integer.parseInt(saveParts[1]);
        int playerY = Integer.parseInt(saveParts[2]);
        int savedHealth = Integer.parseInt(saveParts[3]);
        int savedKeysCollected = Integer.parseInt(saveParts[4]);
        int savedMoveCount = Integer.parseInt(saveParts[5]);
        boolean savedExitUnlocked = Boolean.parseBoolean(saveParts[6]);
        int exitX = Integer.parseInt(saveParts[7]);
        int exitY = Integer.parseInt(saveParts[8]);
        //java parse features lookup: https://codegym.cc/groups/posts/parse-methods-in-java

        World oldLoadedWorld = new World(savedSeed);

        oldLoadedWorld.player.setPlayerPos(new Position(playerX, playerY));
        oldLoadedWorld.health = savedHealth;
        oldLoadedWorld.keysCollected = savedKeysCollected;
        oldLoadedWorld.moveCount = savedMoveCount;
        oldLoadedWorld.exitUnlocked = savedExitUnlocked;
        oldLoadedWorld.exit = new Position(exitX, exitY);

        oldLoadedWorld.keys.clear();
        if (sections.length > 1 && !sections[1].equals("")) {
            String[] keyParts = sections[1].split(";");

            for (String keyPart : keyParts) {
                String[] xy = keyPart.split(":");
                int x = Integer.parseInt(xy[0]);
                int y = Integer.parseInt(xy[1]);
                oldLoadedWorld.keys.add(new Position(x, y));
            }
        }

        oldLoadedWorld.entities.clear();
        if (sections.length > 2 && !sections[2].equals("")) {
            String[] entityParts = sections[2].split(";");

            for (String entityPart : entityParts) {
                String[] xy = entityPart.split(":");
                int x = Integer.parseInt(xy[0]);
                int y = Integer.parseInt(xy[1]);
                oldLoadedWorld.entities.add(new Entity(new Position(x, y)));
            }
        }

        return oldLoadedWorld;
    }

    private void putKeys(){
        for (int i = 0; i < 3; i++) {
            keys.add(randomFloorPosition());
        }
    }

    private void placeExit() {
        exit = randomFloorPosition();
    }

    private void spawnEntities() {
        int noOfEntities = gameRandom.nextInt(20) + 10;

        for (int i = 0; i < noOfEntities; i++) {
            entities.add(new Entity(randomFloorPosition()));

        }
    }

    private void hasKeyPicked() {
        Position playerPos = player.getPlayerPos();
        for(int i = 0; i < keys.size(); i++) {
            if(keys.get(i).equals(playerPos)) {
                keys.remove(i);
                keysCollected += 1;
                if (keysCollected >= 3) {
                    exitUnlocked = true;
                }

                return;
            }
        }
    }

    public boolean isExit(){
        return exitUnlocked && player.getPlayerPos().equals(exit);
    }

    private void updateEntity() {
        if (moveCount % 2 != 0) {
            return;
        }
        gameRandom = new Random(seed + 100 + moveCount);
        for (Entity entity : entities) {
            entity.setPos(randomFloorPosition()); //teleporation > : )
        }
    }

    private void cookedByEntity() {
        Position playerPos = player.getPlayerPos();

        for (Entity entity : entities) {
            if (entity.getPos().equals(playerPos)) {
                health -= 1;

                if (health <= 0) {
                    System.exit(0);
                }

                return;
            }
        }
    }

    public TETile[][] getCurrentView(List<Position> path) {

        // create a sliced 40*70 view of the world without changing base world
        // copy of world has player tile on top
        int width = 70;
        int height = 40;
        TETile[][] frame = new TETile[width][height];

        Position playerPos = player.getPlayerPos();

        int startX = playerPos.getX() - (width / 2);
        int startY = playerPos.getY() - (height / 2);

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                int worldX = startX + x;
                int worldY = startY + y;

                if (worldX >= 0 && worldX < world.length && worldY >= 0 && worldY < world[0].length) {
                    frame[x][y] = world[worldX][worldY];
                } else {
                    frame[x][y] = Tileset.NOTHING;
                }
            }
        }

        for (Position key : keys) {
            int screenX = key.getX() - startX;
            int screenY = key.getY() - startY;

            if ((screenX >= 0) && (screenX < width && screenY >= 0) && (screenY < height)) {
                frame[screenX][screenY] = Tileset.KEY;
            }
        }

        int exitScreenX = exit.getX() - startX;
        int exitScreenY = exit.getY() - startY;

        if ((exitScreenX >= 0) && (exitScreenX < width) && (exitScreenY >= 0) && (exitScreenY < height)) {
            frame[exitScreenX][exitScreenY] = Tileset.EXIT;
        }

        for (Entity entity : entities) {
            Position entityPos = entity.getPos();
            int screenX = entityPos.getX() - startX;
            int screenY = entityPos.getY() - startY;

            if (screenX >= 0 && screenX < width && screenY >= 0 && screenY < height) {
                frame[screenX][screenY] = Tileset.ENTITY;
            }


        }

        frame[width/2][height/2] = Tileset.AVATAR;

        if (path != null) {
            for (Position p : path) {
                int worldX = p.getX() - startX;
                int worldY = p.getY() - startY;

                if (worldX >= 0 && worldX < 70 && worldY >= 0 && worldY < 40) {
                    frame[worldX][worldY] = Tileset.SAND;
                }
            }
        }

        return frame;
    }
    public int getHealth() {
        return health;
    }

    public int getKeysCollected(){
        return keysCollected;
    }
    public String getScreenDescription(int screenX, int screenY) {
        int width = 70;
        int height = 40;

        Position playerPos = player.getPlayerPos();

        int initialX = playerPos.getX() - (width / 2);
        int initialY = playerPos.getY() - (height / 2);

        int worldX = initialX + screenX;
        int worldY = initialY + screenY;

        if (screenX == width / 2 && screenY == height / 2) {
            return "you";
        }

        if (worldX < 0 || worldX >= world.length) {
            return "nothing";
        }

        if (worldY < 0 || worldY >= world[0].length) {
            return "nothing";
        }

        Position mousePos = new Position(worldX, worldY);

        for (Position key : keys) {
            if (key.equals(mousePos)) {
                return "key";
            }
        }

        if (exit.equals(mousePos)) {
            return "exit";
        }

        for (Entity entity : entities) {
            if (entity.getPos().equals(mousePos)) {
                return "entity";
            }
        }

        return world[worldX][worldY].description();
    }


    // this function saves all map components as a string
    // the string is then processed by SaveLoad.java

    public String saveStateString() {
        StringBuilder sb = new StringBuilder();
        sb.append(seed).append(",");
        sb.append(player.getPlayerPos().getX()).append(",");
        sb.append(player.getPlayerPos().getY()).append(",");
        sb.append(health).append(",");
        sb.append(keysCollected).append(",");
        sb.append(moveCount).append(",");
        sb.append(exitUnlocked).append(",");
        sb.append(exit.getX()).append(",");
        sb.append(exit.getY());
        sb.append("|");
        for (int i = 0; i < keys.size(); i++) {
            Position key = keys.get(i);
            sb.append(key.getX()).append(":").append(key.getY());

            if (i < keys.size() - 1) {
                sb.append(";");
            }
        }
        sb.append("|");

        for (int i = 0; i < entities.size(); i++) {
            Entity entity = entities.get(i);
            Position entityPos = entity.getPos();

            sb.append(entityPos.getX()).append(":").append(entityPos.getY());

            if (i < entities.size() - 1) {
                sb.append(";");
            }
        }


        return sb.toString();
    }

    public Avatar getPlayer() {
        return player;
    }

    public TETile[][] getWorld() {
        return world;
    }
}
