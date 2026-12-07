import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Holds and manages the decks of cards (a "shoe" of 8 decks). */
public final class Shoe {
    private static final String[] RANKS = {"A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K"};
    private static final String[] SUITS = {"H", "D", "C", "S"};
    private static final int RESHUFFLE_POINT = 20;

    private final List<Card> cards = new ArrayList<>();
    private final int numDecks;

    public Shoe(int numDecks) {
        this.numDecks = numDecks;
        reset();
    }

    /** Rebuilds all decks and shuffles them. */
    public void reset() {
        cards.clear();
        for (int d = 0; d < numDecks; d++) {
            for (String suit : SUITS) {
                for (String rank : RANKS) {
                    cards.add(new Card(rank, suit));
                }
            }
        }
        shuffle();
    }

    public void shuffle() {
        Collections.shuffle(cards);
    }

    public Card drawCard() {
        if (cards.isEmpty()) {
            reset();
        }
        return cards.remove(cards.size() - 1);
    }

    public int cardsRemaining() {
        return cards.size();
    }

    public boolean needsReshuffle() {
        return cards.size() < RESHUFFLE_POINT;
    }
}
