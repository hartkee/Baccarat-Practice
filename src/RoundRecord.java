import java.util.Locale;

/** One finished round, stored in the history and written to the save file. */
public class RoundRecord {
    private final int roundNumber;
    private final String playerCards;
    private final String bankerCards;
    private final int playerTotal;
    private final int bankerTotal;
    private final String winner;
    private final String betType;
    private final int betAmount;
    private final double net;

    public RoundRecord(int roundNumber, String playerCards, String bankerCards, int playerTotal,
                       int bankerTotal, String winner, String betType, int betAmount, double net) {
        this.roundNumber = roundNumber;
        this.playerCards = playerCards;
        this.bankerCards = bankerCards;
        this.playerTotal = playerTotal;
        this.bankerTotal = bankerTotal;
        this.winner = winner;
        this.betType = betType;
        this.betAmount = betAmount;
        this.net = net;
    }

    public int getRoundNumber() { return roundNumber; }
    public String getWinner() { return winner; }
    public String getBetType() { return betType; }
    public int getBetAmount() { return betAmount; }
    public double getNet() { return net; }

    /** CSV line: ROUND,number,playerCards,bankerCards,playerTotal,bankerTotal,winner,betType,betAmount,net */
    public String toCsv() {
        return "ROUND," + roundNumber + "," + playerCards + "," + bankerCards + "," + playerTotal + ","
                + bankerTotal + "," + winner + "," + betType + "," + betAmount + "," + net;
    }

    /** Rebuilds a record from a split CSV line (parts[0] is "ROUND"). */
    public static RoundRecord fromCsv(String[] p) {
        return new RoundRecord(Integer.parseInt(p[1]), p[2], p[3], Integer.parseInt(p[4]),
                Integer.parseInt(p[5]), p[6], p[7], Integer.parseInt(p[8]), Double.parseDouble(p[9]));
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "#%-3d P: %-11s (%d)  B: %-11s (%d)  %-6s wins | Bet %-6s %4d | %+.2f",
                roundNumber, playerCards, playerTotal, bankerCards, bankerTotal, winner, betType, betAmount, net);
    }
}
