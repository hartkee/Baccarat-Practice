/** Player bet: pays 1:1. */
public class PlayerBet extends Bet {
    public PlayerBet(int amount, HumanPlayer owner) {
        super(amount, owner);
    }

    @Override
    public double calculatePayout() {
        return getAmount() * 1.0;
    }

    @Override
    public String getBetType() {
        return "Player";
    }
}
