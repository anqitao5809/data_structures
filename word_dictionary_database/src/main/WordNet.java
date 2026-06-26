package main;

import java.util.*;

import edu.princeton.cs.algs4.In;

public class WordNet {

    //graph can give hyponymsID List and adjSet (maps ID to ID children)
    //still need ID to String
    //also need String to Set of Integers (it's a set because one word can
    //belong to different synsets)
    private Graph graph;
    private HashMap<Integer, Set<String>> idToStringMap;
    private HashMap<String, Set<Integer>> stringToIDMap;

    public WordNet(String synsetFileName, String hyponymFileName) {
        idToStringMap = new HashMap<>();
        stringToIDMap = new HashMap<>();
        graph = new Graph();
        In synsetIn = new In(synsetFileName);
        while (!synsetIn.isEmpty()) {
            String oneLine = synsetIn.readLine();
            String[] split = oneLine.split(",");
            int id = Integer.parseInt(split[0]);
            String wordsString = split[1];
            String[] words = wordsString.split(" ");
            for (String word : words) {
                if (!stringToIDMap.containsKey(word)) {
                    Set<Integer> childInt = new HashSet<>();
                    childInt.add(id);
                    stringToIDMap.put(word, childInt);
                } else {
                    stringToIDMap.get(word).add(id);
                }
            }
            Set<String> wordSet = new HashSet<>(Arrays.asList(words));
            idToStringMap.put(id, wordSet);
        }

        In hyponymIn = new In(hyponymFileName);
        while (!hyponymIn.isEmpty()) {
            String oneLine = hyponymIn.readLine();
            String[] split = oneLine.split(",");
            int parentID = Integer.parseInt(split[0]);
            Set<Integer> children = new HashSet<>();
            for (int i = 1; i < split.length; i++) {
                int childID = Integer.parseInt(split[i]);
                children.add(childID);
            }
            for (int childID : children) {
                graph.addEdge(parentID, childID);
            }
        }
    }

    public Set<String> getHyponymsString(String word) {
        Set<String> hyponymsStringFinal = new TreeSet<>();
        Set<Integer> idIterate = stringToIDMap.get(word);
        if (idIterate == null) {
            return new HashSet<>();
        }
        for (int id : idIterate) {
            Set<Integer> instanceHyponymsID = graph.getHyponymsID(id);
            for (int instanceID : instanceHyponymsID) {
                hyponymsStringFinal.addAll(idToStringMap.get(instanceID));
            }
        }
        return hyponymsStringFinal;
    }

}

