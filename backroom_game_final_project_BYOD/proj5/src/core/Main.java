package core;

import edu.princeton.cs.algs4.StdDraw;
import tileengine.TERenderer;
import tileengine.Tileset;

import java.awt.*;
import java.util.List;

public class Main {
    public static void main(String[] args) {

        TERenderer ter = new TERenderer();
        ter.initialize(70, 41);

        World w = null;
        String screen = "menu";
        String seedText = "";
        drawMenu();

        boolean colonPressed = false;
        Position lastClickedPos = null;
        List<Position> followPath = null;

        int currMouseX = -1;
        int currMouseY = -1;

        // Game loop starts here
        while (true) {

            boolean stateChanged = false;

            if (screen.equals("world") && w != null && w.isExit()) {
                screen = "menu";
                w = null;
                followPath = null;
                drawMenu();
                StdDraw.pause(500);
            }

            if (StdDraw.hasNextKeyTyped()) {
                char key = StdDraw.nextKeyTyped();

                if (screen.equals("menu")) {
                    if (key == 'n' || key == 'N') {
                        screen = "seed";
                        seedText = "";
                        drawSeedMenu(seedText);
                    } else if (key == 'l' || key == 'L') {
                        String loadState = SaveLoad.load();
                        if (loadState != null) {
                            w = World.SaveString(loadState);
                            screen = "world";
                            stateChanged = true;
                        }

                    } else if (key == 'q' || key == 'Q') {
                        System.exit(0);
                    }
                } else if (screen.equals("seed")) {
                    if (key >= '0' && key <= '9') {
                        seedText = seedText + key;
                        drawSeedMenu(seedText);
                    } else if (key == 's' || key == 'S') {
                        long seed = SeedParser.parseSeed(seedText);
                        w = new World(seed);
                        screen = "world";
                        stateChanged = true;
                    }
                } else if (screen.equals("world")) {
                    stateChanged = keyToDirection(key, w);

                    if (colonPressed && (key == 'q' || key == 'Q')) {
                        SaveLoad.save(w);
                        System.exit(0);
                    }

                    if (key == ':') {
                        colonPressed = true;
                    } else {
                        colonPressed = false;
                    }


                }
            }



            if (screen.equals("world") && StdDraw.isMousePressed()) {
                int mX = (int) StdDraw.mouseX();
                int mY = (int) StdDraw.mouseY();

                if (mX >= 0 && mX < 70 && mY >= 0 && mY < 40) {
                    Position currentClick = new Position(w.getPlayer().getPlayerPos().getX() + mX - 70 / 2,
                            w.getPlayer().getPlayerPos().getY() + mY - 40 / 2);

                    if (w.getWorld()[currentClick.getX()][currentClick.getY()].equals(Tileset.FLOOR)) {
                        if (currentClick.equals(lastClickedPos) && followPath != null) {
                            for (Position p : followPath) {
                                int dx = p.getX() - w.getPlayer().getPlayerPos().getX();
                                int dy = p.getY() - w.getPlayer().getPlayerPos().getY();

                                w.updatePlayer(dx, dy);
                                renderWorld(ter, w, null);
                                StdDraw.pause(150);
                            }
                            followPath = null;
                            lastClickedPos = null;
                        } else if (lastClickedPos != null && !currentClick.equals(lastClickedPos)) {
                                followPath = null;
                                lastClickedPos = null;
                        }
                        else {
                            lastClickedPos = currentClick;
                            followPath = PathFinder.findPath(w, w.getPlayer().getPlayerPos(), currentClick);
                        }
                    }

                    stateChanged = true;
                    StdDraw.pause(200);
                }
            }

            int mouseX = (int) StdDraw.mouseX();
            int mouseY = (int) StdDraw.mouseY();

            if (screen.equals("world") && w != null) {
                if (stateChanged || mouseX != currMouseX || mouseY != currMouseY) {
                    renderWorld(ter, w, followPath);
                    currMouseX = mouseX;
                    currMouseY = mouseY;
                }
            }
            StdDraw.pause(10);
        }
    }

    private static void renderWorld(TERenderer ter, World w, List<Position> path) {
        StdDraw.clear(new Color(0,0,0));
        ter.drawTiles(w.getCurrentView(path));

        int mouseX = (int) StdDraw.mouseX();
        int mouseY = (int) StdDraw.mouseY();

        String description = "";

        if (mouseX >= 0 && mouseX < 70 && mouseY >= 0 && mouseY < 40) {
            description = w.getScreenDescription(mouseX, mouseY);
        }

        StdDraw.setPenColor(Color.WHITE);
        StdDraw.textLeft(1, 40, "Tile: " + description);
        StdDraw.textLeft(20, 40, "HP: " + w.getHealth());
        StdDraw.textLeft(30, 40, "Keys: " + w.getKeysCollected());

        StdDraw.show();

    }

    private static boolean keyToDirection(char key, World w) {
        boolean keyIsDirection = false;
        if (key == 'w' || key == 'W') {
            keyIsDirection =  w.updatePlayer(0, 1);
        } if (key == 'a' || key == 'A') {
            keyIsDirection = w.updatePlayer(-1, 0);
        } if (key == 's' || key == 'S') {
            keyIsDirection = w.updatePlayer(0, -1);
        } if (key == 'd' || key == 'D') {
            keyIsDirection =  w.updatePlayer(1, 0);
        }
        return keyIsDirection;
    }
    private static void drawMenu() {
        StdDraw.clear(new Color(0, 0, 0));
        StdDraw.setPenColor(Color.WHITE);

        StdDraw.text(35, 28, "Fever Dream");
        StdDraw.text(35, 22, "New Game (N)");
        StdDraw.text(35, 20, "Load Game (L)");
        StdDraw.text(35, 18, "Quit (Q)");

        StdDraw.show();
    }

    private static void drawSeedMenu(String seedText) {
        StdDraw.clear(new Color(0, 0, 0));
        StdDraw.setPenColor(Color.WHITE);

        StdDraw.text(35, 25, "Enter Seed");
        StdDraw.text(35, 22, seedText);
        StdDraw.text(35, 18, "Press S to start");

        StdDraw.show();
    }

}

