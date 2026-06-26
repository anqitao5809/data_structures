import edu.princeton.cs.algs4.StdRandom;

import java.awt.*;
import java.util.Map;

import static net.sf.saxon.serialize.charcode.JavaCharacterSet.map;

public class Particle {
    public ParticleFlavor flavor;
    public int lifespan;

    public static final int PLANT_LIFESPAN = 150;
    public static final int FLOWER_LIFESPAN = 75;
    public static final int FIRE_LIFESPAN = 10;
    public static final Map<ParticleFlavor, Integer> LIFESPANS =
            Map.of(ParticleFlavor.FLOWER, FLOWER_LIFESPAN,
                   ParticleFlavor.PLANT, PLANT_LIFESPAN,
                   ParticleFlavor.FIRE, FIRE_LIFESPAN);

    public Particle(ParticleFlavor flavor) {
        this.flavor = flavor;
        this.lifespan = -1;

        if (LIFESPANS.containsKey(flavor)) {
            this.lifespan = LIFESPANS.get(flavor);
        }
    }

    public Color color() {
        if (flavor == ParticleFlavor.EMPTY) {
            return Color.BLACK;
        }
        else if (flavor == ParticleFlavor.SAND) {
            return Color.YELLOW;
        }
        else if (flavor == ParticleFlavor.BARRIER) {
            return Color.GRAY;
        }
        else if (flavor == ParticleFlavor.WATER) {
            return Color.BLUE;
        }
        else if (flavor == ParticleFlavor.FOUNTAIN) {
            return Color.CYAN;
        }
        if (flavor == ParticleFlavor.FLOWER) {
            double ratio = (double) Math.max(0, Math.min(lifespan, FLOWER_LIFESPAN)) / FLOWER_LIFESPAN;
            int r = 120 + (int) Math.round((255 - 120) * ratio);
            int g = 70 + (int) Math.round((141 - 70) * ratio);
            int b = 80 + (int) Math.round((161 - 80) * ratio);
            return new Color(r, g, b);
        }
        if (flavor == ParticleFlavor.PLANT) {
            double ratio = (double) Math.max(0, Math.min(lifespan, PLANT_LIFESPAN)) / PLANT_LIFESPAN;
            int g = 120 + (int) Math.round((255 - 120) * ratio);
            return new Color(0, g, 0);
        }
        if (flavor == ParticleFlavor.FIRE) {
            double ratio = (double) Math.max(0, Math.min(lifespan, FIRE_LIFESPAN)) / FIRE_LIFESPAN;
            int r = (int) Math.round(255 * ratio);
            return new Color(r, 0, 0);
        }

        return Color.GRAY;
    }

    public void moveInto(Particle other) {
        other.flavor = this.flavor;
        other.lifespan = this.lifespan;
        this.flavor = ParticleFlavor.EMPTY;
        this.lifespan = -1;
    }

    public void fall(Map<Direction, Particle> neighbors) {
        if (neighbors.get(Direction.DOWN).flavor == ParticleFlavor.EMPTY){
            this.moveInto(neighbors.get(Direction.DOWN));
        }
    }

    public void flow(Map<Direction, Particle> neighbors) {
        double rand = Math.random();
        if (rand < 0.33) {
            return;
        }
        if (rand < 0.66 && rand >= 0.33) {
            if (neighbors.get(Direction.LEFT).flavor == ParticleFlavor.EMPTY) {
                this.moveInto(neighbors.get(Direction.LEFT));
            }

        }
        if (rand >= 0.66) {
            if (neighbors.get(Direction.RIGHT).flavor == ParticleFlavor.EMPTY) {
                this.moveInto(neighbors.get(Direction.RIGHT));
            }
        }

    }

    public void grow(Map<Direction, Particle> neighbors) {
        int rand = StdRandom.uniformInt(10);

        if (neighbors.get(Direction.UP).flavor == ParticleFlavor.EMPTY && rand == 0) {
            neighbors.get(Direction.UP).flavor = this.flavor;
            neighbors.get(Direction.UP).lifespan = LIFESPANS.get(this.flavor);

        }
        else if (neighbors.get(Direction.LEFT).flavor == ParticleFlavor.EMPTY && rand == 1) {
            neighbors.get(Direction.LEFT).flavor = this.flavor;
            neighbors.get(Direction.LEFT).lifespan = LIFESPANS.get(this.flavor);
        }
        else if (neighbors.get(Direction.RIGHT).flavor == ParticleFlavor.EMPTY && rand == 2) {
            neighbors.get(Direction.RIGHT).flavor = this.flavor;
            neighbors.get(Direction.RIGHT).lifespan = LIFESPANS.get(this.flavor);
        }
        else {
            return;
        }
    }

    public void burnHelper(Map<Direction, Particle> neighbors, Direction dir) {
        if (neighbors.get(dir).flavor == ParticleFlavor.PLANT ||
                neighbors.get(dir).flavor == ParticleFlavor.FLOWER) {
            int rand = StdRandom.uniformInt(10);
            if (rand<4){
                neighbors.get(dir).flavor = ParticleFlavor.FIRE;
                neighbors.get(dir).lifespan = FIRE_LIFESPAN;
            }
        }
    }
    public void burn(Map<Direction, Particle> neighbors) {

        burnHelper(neighbors, Direction.UP);
        burnHelper(neighbors, Direction.LEFT);
        burnHelper(neighbors, Direction.RIGHT);
        burnHelper(neighbors, Direction.DOWN);
    }

    public void action(Map<Direction, Particle> neighbors) {
        if (this.flavor == ParticleFlavor.EMPTY) {
            return;
        }
        if (this.flavor != ParticleFlavor.BARRIER) {
            this.fall(neighbors);
        }
        if (this.flavor == ParticleFlavor.WATER) {
            this.flow(neighbors);
        }
        if (this.flavor == ParticleFlavor.PLANT || this.flavor == ParticleFlavor.FLOWER) {
            this.grow(neighbors);
        }
        if (this.flavor == ParticleFlavor.FIRE) {
            this.burn(neighbors);
        }
    }

    public void decrementLifespan(){
        if (this.lifespan > 0) {
            this.lifespan = this.lifespan - 1;
            if (this.lifespan == 0) {
                this.flavor = ParticleFlavor.EMPTY;
                this.lifespan = -1;

            }

        }

    }
}