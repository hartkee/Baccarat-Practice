import java.util.Locale;

/** The user, who bets virtual chips. The balance can only change through addChips/deductChips. */
public class HumanPlayer extends Participant {
    private double balance;
    private Bet currentBet;

    public HumanPlayer(String name, double startingBalance) {
        super(name.replace(",", " ").trim());
        if (startingBalance < 0) {
            throw new IllegalArgumentException("Starting balance cannot be negative.");
        }
        this.balance = startingBalance;
    }

    /** Creates and stores a bet after validating it against the balance. */
    public Bet placeBet(String type, int amount) {
        if (amount > balance) {
            throw new IllegalArgumentException("You only have " + formatChips(balance) + " chips.");
        }
        Bet bet;
        switch (type) {
            case "Player":
                bet = new PlayerBet(amount, this);
                break;
            case "Banker":
                bet = new BankerBet(amount, this);
                break;
            case "Tie":
                bet = new TieBet(amount, this);
                break;
            default:
                throw new IllegalArgumentException("Unknown bet type: " + type);
        }
        currentBet = bet;
        return bet;
    }

    public void addChips(double chips) {
        if (chips < 0) {
            throw new IllegalArgumentException("Cannot add a negative amount.");
        }
        balance = Math.round((balance + chips) * 100.0) / 100.0;
    }

    public void deductChips(double chips) {
        if (chips < 0 || chips > balance) {
            throw new IllegalArgumentException("Invalid amount to deduct.");
        }
        balance = Math.round((balance - chips) * 100.0) / 100.0;
    }

    public double getBalance() {
        return balance;
    }

    public Bet getCurrentBet() {
        return currentBet;
    }

    public void clearBet() {
        currentBet = null;
    }

    public static String formatChips(double chips) {
        return String.format(Locale.US, "%.2f", chips);
    }

    @Override
    public void displayInfo() {
        System.out.println("Player: " + getName() + "   Balance: " + formatChips(balance) + " chips");
    }
}
