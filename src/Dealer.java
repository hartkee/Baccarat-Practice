/** Deals cards from the shoe into hands. */
public class Dealer extends Participant {
    private final Shoe shoe;

    public Dealer() {
        super("Dealer");
        this.shoe = new Shoe(8);
    }

    /** Reshuffles a fresh shoe if it is running low. Returns true if it did. */
    public boolean prepareShoe() {
        if (shoe.needsReshuffle()) {
            shoe.reset();
            return true;
        }
        return false;
    }

    /** Deals two cards each, alternating Player, Banker, Player, Banker. */
    public void dealInitialCards(Hand player, Hand banker) {
        dealCard(player);
        dealCard(banker);
        dealCard(player);
        dealCard(banker);
    }

    public Card dealCard(Hand hand) {
        Card card = shoe.drawCard();
        hand.addCard(card);
        return card;
    }

    public int cardsRemaining() {
        return shoe.cardsRemaining();
    }

    @Override
    public void displayInfo() {
        System.out.println("Dealer: shoe has " + shoe.cardsRemaining() + " cards remaining.");
    }
}
