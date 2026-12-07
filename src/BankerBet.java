/** Banker bet: pays 1:1 minus a 5% commission (so 0.95:1). */
public class BankerBet extends Bet {
    private final double commissionRate = 0.05;

    public BankerBet(int amount, HumanPlayer owner) {
        super(amount, owner);
    }

    @Override
    public double calculatePayout() {
        return getAmount() * (1.0 - commissionRate);
    }

    @Override
    public String getBetType() {
        return "Banker";
    }
}
