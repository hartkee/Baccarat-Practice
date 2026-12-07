import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** Stores finished rounds and computes statistics. */
public class RoundHistory implements Reportable {
    private final List<RoundRecord> records = new ArrayList<>();

    public void addRecord(RoundRecord record) {
        records.add(record);
    }

    public List<RoundRecord> getRecords() {
        return Collections.unmodifiableList(records);
    }

    public int size() {
        return records.size();
    }

    public int countWinner(String winner) {
        int count = 0;
        for (RoundRecord r : records) {
            if (r.getWinner().equals(winner)) count++;
        }
        return count;
    }

    /** Overload 1: percentage of rounds in which the player's own bet won. */
    public double getWinPercentage() {
        if (records.isEmpty()) return 0;
        int wins = 0;
        for (RoundRecord r : records) {
            if (r.getNet() > 0) wins++;
        }
        return wins * 100.0 / records.size();
    }

    /** Overload 2: percentage of rounds that ended with the given result ("Player", "Banker" or "Tie"). */
    public double getWinPercentage(String winner) {
        if (records.isEmpty()) return 0;
        return countWinner(winner) * 100.0 / records.size();
    }

    /** Current streak of consecutive winning bets (a push does not break it, a loss does). */
    public int getStreak() {
        int streak = 0;
        for (RoundRecord r : records) {
            if (r.getNet() > 0) streak++;
            else if (r.getNet() < 0) streak = 0;
        }
        return streak;
    }

    public int getBestStreak() {
        int streak = 0, best = 0;
        for (RoundRecord r : records) {
            if (r.getNet() > 0) {
                streak++;
                best = Math.max(best, streak);
            } else if (r.getNet() < 0) {
                streak = 0;
            }
        }
        return best;
    }

    public double getNetChange() {
        double total = 0;
        for (RoundRecord r : records) total += r.getNet();
        return Math.round(total * 100.0) / 100.0;
    }

    /** Returns the last n rounds as printable lines. */
    public String recentHistory(int n) {
        if (records.isEmpty()) return "  No rounds played yet.\n";
        StringBuilder sb = new StringBuilder();
        int start = Math.max(0, records.size() - n);
        for (int i = start; i < records.size(); i++) {
            sb.append("  ").append(records.get(i)).append("\n");
        }
        return sb.toString();
    }

    @Override
    public String generateReport() {
        if (records.isEmpty()) return "  No rounds played yet.\n";
        StringBuilder sb = new StringBuilder();
        sb.append(String.format(Locale.US, "  Rounds played : %d%n", records.size()));
        sb.append(String.format(Locale.US, "  Player wins   : %d (%.1f%%)%n", countWinner("Player"), getWinPercentage("Player")));
        sb.append(String.format(Locale.US, "  Banker wins   : %d (%.1f%%)%n", countWinner("Banker"), getWinPercentage("Banker")));
        sb.append(String.format(Locale.US, "  Ties          : %d (%.1f%%)%n", countWinner("Tie"), getWinPercentage("Tie")));
        sb.append(String.format(Locale.US, "  Your bets won : %.1f%% of rounds%n", getWinPercentage()));
        sb.append(String.format(Locale.US, "  Win streak    : %d current, %d best%n", getStreak(), getBestStreak()));
        sb.append(String.format(Locale.US, "  Net chip change: %+.2f%n", getNetChange()));
        return sb.toString();
    }
}
