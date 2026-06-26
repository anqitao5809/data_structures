package main;

//import java.sql.Time;
import java.util.Collection;
import java.util.HashMap;
import edu.princeton.cs.algs4.In;
//import net.sf.saxon.functions.Minimax;

import static main.TimeSeries.MAX_YEAR;
import static main.TimeSeries.MIN_YEAR;

/**
 * An object that provides utility methods for making queries on the
 * Google NGrams dataset (or a subset thereof).
 *
 * An NGramMap stores pertinent data from a "words file" and a "counts
 * file". It is not a map in the strict sense, but it does provide additional
 * functionality.
 *
 * @author Josh Hug
 */
public class NGramMap {

    private HashMap<String, TimeSeries> words;
    private TimeSeries years;

    /**
     * Constructs an NGramMap from WORDHISTORYFILENAME and YEARHISTORYFILENAME.
     */
    public NGramMap(String wordHistoryFilename, String yearHistoryFilename) {
        words = new HashMap<String, TimeSeries>();
        years = new TimeSeries();
        In wordsIn = new In(wordHistoryFilename);
        while (!wordsIn.isEmpty()) {
            String word = wordsIn.readString();
            int year = wordsIn.readInt();
            double count = wordsIn.readDouble();
            wordsIn.readInt();
            //if words has word, then ts put, if words doesn't have word, then create new ts and put
            if (!words.containsKey(word)) {
                TimeSeries ts = new TimeSeries();
                words.put(word, ts);
            }
            words.get(word).put(year, count);
        }

        In yearsIn = new In(yearHistoryFilename);
        while (yearsIn.hasNextLine()) {
            String oneLine = yearsIn.readLine();
            String[] split = oneLine.split(",");
            int year = Integer.parseInt(split[0]);
            double count = Double.parseDouble(split[1]);
            years.put(year, count);
        }
    }

    /**
     * Provides the history of WORD between STARTYEAR and ENDYEAR, inclusive of both ends. The
     * returned TimeSeries should be a copy, not a link to this NGramMap's TimeSeries. In other
     * words, changes made to the object returned by this function should not also affect the
     * NGramMap. This is also known as a "defensive copy". If the word is not in the data files,
     * returns an empty TimeSeries.
     */
    public TimeSeries countHistory(String word, int startYear, int endYear) {
        return new TimeSeries(words.get(word), startYear, endYear);
    }

    /**
     * Provides the history of WORD. The returned TimeSeries should be a copy, not a link to this
     * NGramMap's TimeSeries. In other words, changes made to the object returned by this function
     * should not also affect the NGramMap. This is also known as a "defensive copy". If the word
     * is not in the data files, returns an empty TimeSeries.
     */
    public TimeSeries countHistory(String word) {
        return new TimeSeries(words.get(word), MIN_YEAR, MAX_YEAR);
    }

    /**
     * Returns a defensive copy of the total number of words recorded per year in all volumes.
     */
    public TimeSeries totalCountHistory() {
        return new TimeSeries(years, MIN_YEAR, MAX_YEAR);
    }

    /**
     * Provides a TimeSeries containing the relative frequency per year of WORD between STARTYEAR
     * and ENDYEAR, inclusive of both ends. If the word is not in the data files, returns an empty
     * TimeSeries.
     */
    public TimeSeries weightHistory(String word, int startYear, int endYear) {
        TimeSeries history = words.get(word);
        if (history == null) {
            return new TimeSeries();
        }
        return new TimeSeries(history.dividedBy(years), startYear, endYear);
    }

    /**
     * Provides a TimeSeries containing the relative frequency per year of WORD compared to all
     * words recorded in that year. If the word is not in the data files, returns an empty
     * TimeSeries.
     */
    public TimeSeries weightHistory(String word) {
        TimeSeries history = words.get(word);
        if (history == null) {
            return new TimeSeries();
        }
        return new TimeSeries(history.dividedBy(years), MIN_YEAR, MAX_YEAR);
    }

    /**
     * Provides the summed relative frequency per year of all words in WORDS between STARTYEAR and
     * ENDYEAR, inclusive of both ends. If a word does not exist in this time frame, ignore it
     * rather than throwing an exception.
     */
    public TimeSeries summedWeightHistory(Collection<String> wordsInput,
                                          int startYear, int endYear) {
        TimeSeries sum = new TimeSeries();
        for (String word : wordsInput) {
            TimeSeries ts = weightHistory(word, startYear, endYear);
            for (int year : ts.keySet()) {
                if (sum.containsKey(year)) {
                    sum.put(year, sum.get(year) + ts.get(year));
                } else {
                    sum.put(year, ts.get(year));
                }
            }
        }
        return sum;
    }

    /**
     * Returns the summed relative frequency per year of all words in WORDS. If a word does not
     * exist in this time frame, ignore it rather than throwing an exception.
     */
    public TimeSeries summedWeightHistory(Collection<String> wordsInput) {
        TimeSeries sum = new TimeSeries();
        for (String word : wordsInput) {
            TimeSeries ts = weightHistory(word, MIN_YEAR, MAX_YEAR);

            for (int year : ts.keySet()) {
                if (sum.containsKey(year)) {
                    sum.put(year, sum.get(year) + ts.get(year));
                } else {
                    sum.put(year, ts.get(year));
                }
            }
        }
        return sum;
    }
}
