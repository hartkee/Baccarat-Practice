/** Represents a single playing card. */
public class Card {
    private final String rank;   // A, 2-10, J, Q, K
    private final String suit;   // H, D, C, S

    public Card(String rank, String suit) {
        this.rank = rank;
        this.suit = suit;
    }

    public String getRank() {
        return rank;
    }

    public String getSuit() {
        return suit;
    }

    /** Baccarat value: A = 1, 2-9 = face value, 10/J/Q/K = 0. */
    public int getBaccaratValue() {
        switch (rank) {
            case "A":
                return 1;
            case "10":
            case "J":
            case "Q":
            case "K":
                return 0;
            default:
                return Integer.parseInt(rank);
        }
    }

    @Override
    public String toString() {
        return rank + suit;
    }
}
