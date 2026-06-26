package main;

import browser.NgordnetQuery;
import browser.NgordnetQueryHandler;

import java.util.List;

public class HistoryTextHandler extends NgordnetQueryHandler {
    private NGramMap ngram;

    @Override
    public String handle(NgordnetQuery q) {
        List<String> words = q.words();
        int startYear = q.startYear();
        int endYear = q.endYear();

        StringBuilder response = new StringBuilder();

        for (String word : words) {
            TimeSeries weightedHistory = ngram.weightHistory(word, startYear, endYear);
            response.append(word).append(": ").append(weightedHistory.toString()).append("\n");
        }
        return response.toString();
    }

    public HistoryTextHandler(NGramMap map) {
        ngram = map;
    }
}
