import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

/** Saves and loads the player's balance and round history as a CSV text file. */
public class FileStorage {
    /** Everything read back from the save file. */
    public static class SaveData {
        public final String name;
        public final double balance;
        public final boolean learningMode;
        public final RoundHistory history;

        SaveData(String name, double balance, boolean learningMode, RoundHistory history) {
            this.name = name;
            this.balance = balance;
            this.learningMode = learningMode;
            this.history = history;
        }
    }

    private final String filePath;

    public FileStorage(String filePath) {
        this.filePath = filePath;
    }

    public boolean save(HumanPlayer player, RoundHistory history, boolean learningMode) {
        try (PrintWriter out = new PrintWriter(new FileWriter(filePath))) {
            out.println("PLAYER," + player.getName() + "," + player.getBalance() + "," + learningMode);
            for (RoundRecord r : history.getRecords()) {
                out.println(r.toCsv());
            }
            return true;
        } catch (IOException e) {
            System.out.println("Could not save: " + e.getMessage());
            return false;
        }
    }

    /** Returns the saved data, or null if there is no file or it cannot be read. */
    public SaveData load() {
        File file = new File(filePath);
        if (!file.exists()) return null;
        try (BufferedReader in = new BufferedReader(new FileReader(file))) {
            String line = in.readLine();
            if (line == null) return null;
            String[] head = line.split(",", -1);
            if (head.length < 4 || !head[0].equals("PLAYER")) return null;
            String name = head[1];
            double balance = Double.parseDouble(head[2]);
            boolean learning = Boolean.parseBoolean(head[3]);

            RoundHistory history = new RoundHistory();
            while ((line = in.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",", -1);
                if (parts[0].equals("ROUND")) {
                    history.addRecord(RoundRecord.fromCsv(parts));
                }
            }
            return new SaveData(name, balance, learning, history);
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }
}
