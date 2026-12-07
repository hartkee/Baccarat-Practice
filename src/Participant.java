/** Common base for the people in the game. */
public abstract class Participant {
    private final String name;
    private final Hand hand = new Hand();

    protected Participant(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public Hand getHand() {
        return hand;
    }

    public abstract void displayInfo();
}
