package core;

public class SeedParser {
    public static long parseSeed(String input) {
        // If no seed is provided, generate a "random" seed based on current time.
        // The input comes from the User Interface, which is not written yet in 5B.
        if (input == null || input.equals("")) {
            return System.currentTimeMillis();
        }
        return Long.parseLong(input);
    }
}
