import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Holds the cards of one side (Player or Banker). */
public class Hand {
    private final List<Card> cards = new ArrayList<>();

    public void addCard(Card card) {
        cards.add(card);
    }

    /** Total is the sum of card values modulo 10. */
    public int getTotal() {
        int sum = 0;
        for (Card c : cards) {
            sum += c.getBaccaratValue();
        }
        return sum % 10;
    }

    /** A natural is a two-card total of 8 or 9. */
    public boolean isNatural() {
        return cards.size() == 2 && getTotal() >= 8;
    }

    public int size() {
        return cards.size();
    }

    public List<Card> getCards() {
        return Collections.unmodifiableList(cards);
    }

    public void clear() {
        cards.clear();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cards.size(); i++) {
            if (i > 0) sb.append(' ');
            sb.append(cards.get(i));
        }
        return sb.toString();
    }
}
