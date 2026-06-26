package core;

import java.io.File;
import edu.princeton.cs.algs4.In;
import edu.princeton.cs.algs4.Out;

public class SaveLoad {

    public static void save(World w) {
        String saveState = w.saveStateString();
        String filename = "save.txt";

        Out out = new Out(filename);
        out.println(saveState);
        out.close();
    }

    public static String load() {
        String filename = "save.txt";
        File file = new File(filename);

        if (file.exists()) {
            In in = new In(file);
            if (in.hasNextLine()) {
                return in.readLine();
            }
        }
        return null;
    }
}
