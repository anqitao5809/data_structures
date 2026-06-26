package core;

import tileengine.Tileset;

import java.util.*;

public class PathFinder {

    public static List<Position> findPath(World w, Position start, Position target) {

        if (!w.getWorld()[target.getX()][target.getY()].equals(Tileset.FLOOR)) {
            return null;
        }
        Queue<Position> fringe = new LinkedList<Position>();  //addLast and remove First
        Set<Position> marked = new HashSet<>();
        Map<Position, Position> edgeTo = new HashMap<>();
        Map<Position, Integer> distTo = new HashMap<>();

        fringe.add(start);
        marked.add(start);
        distTo.put(start, 0);

        while (!fringe.isEmpty()) {
            Position v = fringe.remove();

            if (v.equals(target)) {
                List<Position> path = new ArrayList<>();
                path.addFirst(target);
                Position current = target;

                while(current != null && !current.equals(start)) {
                    path.addFirst(current);
                    current = edgeTo.get(current);
                }

                return path;

            }

            for (Position n : getNeighbors(w, v)) {
                if (!marked.contains(n)) {
                    marked.add(n);
                    fringe.add(n);
                    edgeTo.put(n, v);
                    distTo.put(n, distTo.get(v) + 1);
                }
            }
        }
        return null;
    }

    private static List<Position> getNeighbors(World w, Position p) {
        List<Position> neighbors = new ArrayList<>();
        Position neighbor = new Position(p.getX() - 1, p.getY());
        if (w.getWorld()[neighbor.getX()][neighbor.getY()].equals(Tileset.FLOOR)) {
            neighbors.add(neighbor);
        }
        neighbor = new Position(p.getX() + 1, p.getY());
        if (w.getWorld()[neighbor.getX()][neighbor.getY()].equals(Tileset.FLOOR)) {
            neighbors.add(neighbor);
        }
        neighbor = new Position(p.getX(), p.getY() - 1);
        if (w.getWorld()[neighbor.getX()][neighbor.getY()].equals(Tileset.FLOOR)) {
            neighbors.add(neighbor);
        }
        neighbor = new Position(p.getX(), p.getY() + 1);
        if (w.getWorld()[neighbor.getX()][neighbor.getY()].equals(Tileset.FLOOR)) {
            neighbors.add(neighbor);
        }

        return neighbors;
    }
}
