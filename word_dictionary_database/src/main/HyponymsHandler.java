package main;

import browser.NgordnetQuery;
import browser.NgordnetQueryHandler;

import java.util.*;

public class HyponymsHandler extends NgordnetQueryHandler {
    private WordNet wn;
    private NGramMap ngram;

    public HyponymsHandler(WordNet wordNet, NGramMap nGramMap) {
        wn = wordNet;
        ngram = nGramMap;
    }

    @Override
    public String handle(NgordnetQuery q) {
        int k = q.k();

        List<String> words = q.words();
        if (words == null || words.isEmpty()) {
            return "[]";
        }
        Set<String> intersectionHyponyms = new HashSet<>(wn.getHyponymsString(words.get(0)));
        int startYear = q.startYear();
        int endYear = q.endYear();

        for (int i = 1; i < words.toArray().length; i++) {
            Set<String> currentHyponyms = wn.getHyponymsString(words.get(i));
            intersectionHyponyms.retainAll(currentHyponyms);

            if (intersectionHyponyms.isEmpty()) {
                break;
            }
        }
        if (k == 0) {
            TreeSet<String> finalResult = new TreeSet<>(intersectionHyponyms);
            return finalResult.toString();
        } else {
            HashMap<String, Double> wordToCount = new HashMap<>();
            for (String word : intersectionHyponyms) {
                Double count = ngram.totalCount(word, startYear, endYear);
                if (count > 0) {
                    wordToCount.put(word, count);
                }
            }
            List<String> existingWords = new ArrayList<>(wordToCount.keySet());
            existingWords.sort((w1, w2) -> Double.compare(wordToCount.get(w2), wordToCount.get(w1)));
            TreeSet<String> finalPopularResult = new TreeSet<>();
            int num = Math.min(k, existingWords.size());
            for (int i = 0; i < num; i++) {
                finalPopularResult.add(existingWords.get(i));
            }
            return finalPopularResult.toString();
        }
    }
}
