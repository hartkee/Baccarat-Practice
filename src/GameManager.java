import java.util.Scanner;

/** Controls the menu and the overall flow of the game. */
public class GameManager {
    private static final int STARTING_BALANCE = 1000;
    private static final String SAVE_FILE = "baccarat_save.csv";

    private final Scanner scanner = new Scanner(System.in);
    private final Dealer dealer = new Dealer();
    private final FileStorage storage = new FileStorage(SAVE_FILE);
    private HumanPlayer player;
    private RoundHistory history = new RoundHistory();
    private boolean learningMode = true;

    public void start() {
        System.out.println("=== BACCARAT PRACTICE AND SCORE TRACKER ===");
        System.out.println("Virtual chips only. No real money is involved.\n");
        loadOrCreateProfile();
        showMenu();
    }

    private void loadOrCreateProfile() {
        FileStorage.SaveData data = storage.load();
        if (data != null) {
            player = new HumanPlayer(data.name, data.balance);
            history = data.history;
            learningMode = data.learningMode;
            System.out.println("Welcome back, " + player.getName() + "! Progress loaded ("
                    + history.size() + " rounds).");
        } else {
            System.out.print("No saved profile found. Enter your name: ");
            String name = readLine().trim();
            if (name.isEmpty()) name = "Player1";
            player = new HumanPlayer(name, STARTING_BALANCE);
            System.out.println("Profile created with " + STARTING_BALANCE + " virtual chips.");
        }
    }

    public void showMenu() {
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("=== BACCARAT PRACTICE AND SCORE TRACKER ===");
            player.displayInfo();
            System.out.println("[1] Play Round  [2] Statistics  [3] History");
            System.out.println("[4] Learning Mode: " + (learningMode ? "ON" : "OFF") + "  [5] Save  [6] Exit");
            int choice = readInt("Choose: ", 1, 6);
            switch (choice) {
                case 1:
                    playRound();
                    break;
                case 2:
                    System.out.println("\n--- STATISTICS ---");
                    System.out.print(history.generateReport());
                    break;
                case 3:
                    System.out.println("\n--- LAST 10 ROUNDS ---");
                    System.out.print(history.recentHistory(10));
                    break;
                case 4:
                    learningMode = !learningMode;
                    System.out.println("Learning Mode is now " + (learningMode ? "ON" : "OFF") + ".");
                    break;
                case 5:
                    saveProgress();
                    break;
                default:
                    saveProgress();
                    System.out.println("Goodbye!");
                    running = false;
            }
        }
    }

    public void playRound() {
        if (player.getBalance() < Bet.MIN_BET) {
            System.out.println("You don't have enough chips for the minimum bet (" + Bet.MIN_BET + ").");
            if (askYesNo("Get a fresh " + STARTING_BALANCE + " practice chips? (y/n): ")) {
                player.addChips(STARTING_BALANCE);
            } else {
                return;
            }
        }

        // 1. Bet
        System.out.println("\n--- PLACE YOUR BET ---");
        System.out.println("[1] Player (pays 1:1)  [2] Banker (pays 0.95:1, 5% commission)  [3] Tie (pays 8:1)");
        int choice = readInt("Bet on: ", 1, 3);
        String type = choice == 1 ? "Player" : choice == 2 ? "Banker" : "Tie";
        int maxAllowed = (int) Math.min(Bet.MAX_BET, Math.floor(player.getBalance()));
        Bet bet = null;
        while (bet == null) {
            int amount = readInt("Bet amount (" + Bet.MIN_BET + "-" + maxAllowed + ", 0 to cancel): ", 0, Integer.MAX_VALUE);
            if (amount == 0) return;
            try {
                bet = player.placeBet(type, amount);
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid bet: " + e.getMessage());
            }
        }

        // 2. Deal and draw
        if (dealer.prepareShoe()) {
            System.out.println("(A new shoe was shuffled.)");
        }
        BaccaratRound round = new BaccaratRound(dealer);
        round.play();
        String winner = round.getWinner();

        System.out.println("\n--- ROUND RESULT ---");
        System.out.println("Player: " + round.getPlayerHand() + "  = " + round.getPlayerHand().getTotal());
        System.out.println("Banker: " + round.getBankerHand() + "  = " + round.getBankerHand().getTotal());
        System.out.println("Winner: " + winner.toUpperCase());

        // 3. Settle (polymorphic payout: each Bet subclass knows its own payout)
        double net;
        if (winner.equals(bet.getBetType())) {
            net = Math.round(bet.calculatePayout() * 100.0) / 100.0;
            player.addChips(net);
            System.out.println("Your " + bet.getBetType() + " bet WON! +" + HumanPlayer.formatChips(net) + " chips.");
        } else if (winner.equals("Tie")) {
            net = 0;
            System.out.println("Round ended in a Tie, so your " + bet.getBetType() + " bet is returned (push).");
        } else {
            net = -bet.getAmount();
            player.deductChips(bet.getAmount());
            System.out.println("Your " + bet.getBetType() + " bet lost. -" + bet.getAmount() + " chips.");
        }
        System.out.println("New balance: " + HumanPlayer.formatChips(player.getBalance()) + " chips.");

        // 4. Record
        history.addRecord(new RoundRecord(history.size() + 1, round.getPlayerHand().toString(),
                round.getBankerHand().toString(), round.getPlayerHand().getTotal(),
                round.getBankerHand().getTotal(), winner, bet.getBetType(), bet.getAmount(), net));
        player.clearBet();

        // 5. Learning Mode
        if (learningMode) {
            System.out.println("\n--- WHY IT HAPPENED (Learning Mode) ---");
            System.out.print(round.generateReport());
        }
    }

    private void saveProgress() {
        if (storage.save(player, history, learningMode)) {
            System.out.println("Progress saved to " + SAVE_FILE + ".");
        }
    }

    // ---------- input helpers ----------

    private String readLine() {
        if (!scanner.hasNextLine()) {
            saveProgressQuietly();
            System.exit(0);
        }
        return scanner.nextLine();
    }

    private void saveProgressQuietly() {
        if (player != null) storage.save(player, history, learningMode);
    }

    private int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String text = readLine().trim();
            try {
                int value = Integer.parseInt(text);
                if (value >= min && value <= max) return value;
            } catch (NumberFormatException ignored) {
                // fall through to the message below
            }
            System.out.println("Please enter a whole number" + (max == Integer.MAX_VALUE
                    ? " from " + min + " up." : " from " + min + " to " + max + "."));
        }
    }

    private boolean askYesNo(String prompt) {
        while (true) {
            System.out.print(prompt);
            String text = readLine().trim().toLowerCase();
            if (text.equals("y") || text.equals("yes")) return true;
            if (text.equals("n") || text.equals("no")) return false;
        }
    }
}
