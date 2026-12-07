/** Abstract wager. Each bet type decides its own payout. */
public abstract class Bet {
    public static final int MIN_BET = 10;
    public static final int MAX_BET = 500;

    private final int amount;
    private final HumanPlayer owner;

    protected Bet(int amount, HumanPlayer owner) {
        if (amount < MIN_BET || amount > MAX_BET) {
            throw new IllegalArgumentException(
                    "Bet must be between " + MIN_BET + " and " + MAX_BET + " chips.");
        }
        this.amount = amount;
        this.owner = owner;
    }

    public int getAmount() {
        return amount;
    }

    public HumanPlayer getOwner() {
        return owner;
    }

    /** Net winnings if this bet wins (the stake itself is not included). */
    public abstract double calculatePayout();

    /** "Player", "Banker" or "Tie". */
    public abstract String getBetType();
}
