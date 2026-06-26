package main;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

public class Graph {
    private HashMap<Integer, Set<Integer>> adjSet = new HashMap<>();

    public void addEdge(int parent, int child) {
        if (!adjSet.containsKey(parent)) {
            Set<Integer> childSet = new HashSet<>();
            childSet.add(child);
            adjSet.put(parent, childSet);
        } else {
            adjSet.get(parent).add(child);
        }
    }

    public Set<Integer> getHyponymsID(int root) {
        Set<Integer> hyponymID = new HashSet<>();
        traverseGraph(root, hyponymID);
        return hyponymID;
    }

    public void traverseGraph(int root, Set<Integer> traverseResult) {
        if (traverseResult.contains(root)) {
            return;
        }
        traverseResult.add(root);
        if (adjSet.containsKey(root)) {
            for (int child : adjSet.get(root)) {
                traverseGraph(child, traverseResult);
            }
        }
    }
}
