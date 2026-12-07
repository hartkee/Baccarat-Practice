import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Runs one round of Punto Banco Baccarat and applies the drawing rules. */
public class BaccaratRound implements Reportable {
    private final Dealer dealer;
    private final Hand playerHand = new Hand();
    private final Hand bankerHand = new Hand();
    private final List<String> steps = new ArrayList<>();
    private String winner;

    public BaccaratRound(Dealer dealer) {
        this.dealer = dealer;
    }

    public void play() {
        dealer.dealInitialCards(playerHand, bankerHand);
        steps.add("Two cards dealt to each side. Player: " + playerHand + " = " + playerHand.getTotal()
                + ". Banker: " + bankerHand + " = " + bankerHand.getTotal() + ".");

        if (playerHand.isNatural() || bankerHand.isNatural()) {
            String who = playerHand.isNatural() && bankerHand.isNatural() ? "Both sides have"
                    : playerHand.isNatural() ? "Player has" : "Banker has";
            steps.add(who + " a natural (8 or 9), so no more cards are drawn.");
        } else {
            Card playerThird = null;
            int playerTotal = playerHand.getTotal();
            if (shouldPlayerDraw()) {
                playerThird = dealer.dealCard(playerHand);
                steps.add("Player has " + playerTotal + " (0-5), so Player draws a third card: " + playerThird
                        + " (value " + playerThird.getBaccaratValue() + "). Player now has " + playerHand.getTotal() + ".");
            } else {
                steps.add("Player has " + playerTotal + " (6 or 7), so Player stands.");
            }

            int bankerTotal = bankerHand.getTotal();
            boolean bankerDraws = shouldBankerDraw(playerThird);
            if (playerThird == null) {
                steps.add("Player stood, so Banker uses the simple rule: draw on 0-5, stand on 6-7. Banker has "
                        + bankerTotal + ", so Banker " + (bankerDraws ? "draws." : "stands."));
            } else {
                steps.add("Banker has " + bankerTotal + " and Player's third card has value "
                        + playerThird.getBaccaratValue() + ". " + bankerRuleText(bankerTotal)
                        + " So Banker " + (bankerDraws ? "draws." : "stands."));
            }
            if (bankerDraws) {
                Card bankerThird = dealer.dealCard(bankerHand);
                steps.add("Banker draws " + bankerThird + " (value " + bankerThird.getBaccaratValue()
                        + "). Banker now has " + bankerHand.getTotal() + ".");
            }
        }

        winner = determineWinner();
        steps.add("Final totals: Player " + playerHand.getTotal() + ", Banker " + bankerHand.getTotal()
                + ". " + (winner.equals("Tie") ? "Equal totals, so the round is a Tie."
                : "The hand closer to 9 wins: " + winner + " wins."));
    }

    /** Player draws on 0-5 and stands on 6-7 (only called when there is no natural). */
    public boolean shouldPlayerDraw() {
        return playerHand.getTotal() <= 5;
    }

    /**
     * Banker third-card rule.
     * @param playerThird the Player's third card, or null if the Player stood
     */
    public boolean shouldBankerDraw(Card playerThird) {
        int banker = bankerHand.getTotal();
        if (playerThird == null) {
            return banker <= 5;
        }
        int p = playerThird.getBaccaratValue();
        switch (banker) {
            case 0:
            case 1:
            case 2:
                return true;
            case 3:
                return p != 8;
            case 4:
                return p >= 2 && p <= 7;
            case 5:
                return p >= 4 && p <= 7;
            case 6:
                return p == 6 || p == 7;
            default:
                return false;
        }
    }

    private String bankerRuleText(int bankerTotal) {
        switch (bankerTotal) {
            case 0:
            case 1:
            case 2:
                return "With 0-2, Banker always draws.";
            case 3:
                return "With 3, Banker draws unless Player's third card is 8.";
            case 4:
                return "With 4, Banker draws only if Player's third card is 2-7.";
            case 5:
                return "With 5, Banker draws only if Player's third card is 4-7.";
            case 6:
                return "With 6, Banker draws only if Player's third card is 6 or 7.";
            default:
                return "With 7, Banker always stands.";
        }
    }

    public String determineWinner() {
        int p = playerHand.getTotal();
        int b = bankerHand.getTotal();
        if (p > b) return "Player";
        if (b > p) return "Banker";
        return "Tie";
    }

    public Hand getPlayerHand() {
        return playerHand;
    }

    public Hand getBankerHand() {
        return bankerHand;
    }

    public String getWinner() {
        return winner;
    }

    public List<String> getSteps() {
        return Collections.unmodifiableList(steps);
    }

    @Override
    public String generateReport() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < steps.size(); i++) {
            sb.append("  ").append(i + 1).append(". ").append(steps.get(i)).append("\n");
        }
        return sb.toString();
    }
}
