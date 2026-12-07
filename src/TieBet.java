/** Tie bet: pays 8:1. */
public class TieBet extends Bet {
    public TieBet(int amount, HumanPlayer owner) {
        super(amount, owner);
    }

    @Override
    public double calculatePayout() {
        return getAmount() * 8.0;
    }

    @Override
    public String getBetType() {
        return "Tie";
    }
}
