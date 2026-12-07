import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBoxMenuItem;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JToggleButton;
import javax.swing.KeyStroke;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

/**
 * The game screen (table, bet controls, tabs). It only handles display and clicks;
 * all game rules live in the same classes the console version uses.
 * GameUI places this panel inside a window.
 */
public class GamePanel extends JPanel {
    private static final int STARTING_BALANCE = 1000;
    private static final String SAVE_FILE = "baccarat_save.csv";
    private static final String[] BET_TYPES = {"Player", "Banker", "Tie"};

    private static final Color FELT = new Color(0, 96, 64);
    private static final Color FELT_DARK = new Color(0, 66, 44);
    private static final Color GOLD = new Color(255, 215, 90);

    // game objects
    private final Dealer dealer = new Dealer();
    private final FileStorage storage = new FileStorage(SAVE_FILE);
    private HumanPlayer player;
    private RoundHistory history = new RoundHistory();
    private boolean learningMode = true;
    private String lastReport = "";

    // animation state
    private boolean animating = false;
    private Timer dealTimer;
    private int playerSum, bankerSum;

    // widgets
    private JLabel balanceLabel, shoeLabel, playerTotalLabel, bankerTotalLabel, resultLabel, statusLabel;
    private JPanel playerCards, bankerCards;
    private final JToggleButton[] betButtons = new JToggleButton[3];
    private JSpinner amountSpinner;
    private JButton dealButton;
    private JTextArea learningArea, statsArea, historyArea;
    private JCheckBoxMenuItem learningMenuItem;

    public GamePanel() {
        super(new BorderLayout());
        loadOrCreateProfile();
        buildUI();
        refreshAll();
    }

    // ------------------------------------------------------------ profile

    private void loadOrCreateProfile() {
        FileStorage.SaveData data = storage.load();
        if (data != null) {
            player = new HumanPlayer(data.name, data.balance);
            history = data.history;
            learningMode = data.learningMode;
        } else {
            player = new HumanPlayer(askName(), STARTING_BALANCE);
        }
    }

    private String askName() {
        String name = JOptionPane.showInputDialog(this, "Enter your name to create a profile\n"
                + "(you start with " + STARTING_BALANCE + " virtual chips):",
                "New Profile", JOptionPane.QUESTION_MESSAGE);
        if (name == null || name.trim().isEmpty()) {
            return "Player1";
        }
        return name.trim();
    }

    // ----------------------------------------------------------- building

    private void buildUI() {
        add(buildHeader(), BorderLayout.NORTH);
        add(buildTable(), BorderLayout.CENTER);
        add(buildSidePanel(), BorderLayout.EAST);
        add(buildControls(), BorderLayout.SOUTH);
    }

    public JMenuBar createMenuBar() {
        JMenuBar bar = new JMenuBar();

        JMenu file = new JMenu("File");
        JMenuItem save = new JMenuItem("Save Progress");
        save.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, KeyEvent.CTRL_DOWN_MASK));
        save.addActionListener(e -> saveProgress());
        JMenuItem newProfile = new JMenuItem("New Profile (reset)...");
        newProfile.addActionListener(e -> newProfile());
        JMenuItem exit = new JMenuItem("Save and Exit");
        exit.addActionListener(e -> exitApp());
        file.add(save);
        file.add(newProfile);
        file.addSeparator();
        file.add(exit);

        JMenu options = new JMenu("Options");
        learningMenuItem = new JCheckBoxMenuItem("Learning Mode", learningMode);
        learningMenuItem.addActionListener(e -> {
            learningMode = learningMenuItem.isSelected();
            refreshLearning();
        });
        options.add(learningMenuItem);

        JMenu help = new JMenu("Help");
        JMenuItem rules = new JMenuItem("Baccarat Rules");
        rules.addActionListener(e -> showRules());
        help.add(rules);

        bar.add(file);
        bar.add(options);
        bar.add(help);
        return bar;
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(FELT_DARK);
        header.setBorder(new EmptyBorder(10, 16, 10, 16));

        JLabel title = new JLabel("BACCARAT PRACTICE AND SCORE TRACKER");
        title.setForeground(GOLD);
        title.setFont(new Font(Font.SERIF, Font.BOLD, 22));

        balanceLabel = new JLabel();
        balanceLabel.setForeground(Color.WHITE);
        balanceLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        shoeLabel = new JLabel();
        shoeLabel.setForeground(new Color(200, 230, 215));
        shoeLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));

        JPanel info = new JPanel(new FlowLayout(FlowLayout.RIGHT, 22, 0));
        info.setOpaque(false);
        info.add(shoeLabel);
        info.add(balanceLabel);

        header.add(title, BorderLayout.WEST);
        header.add(info, BorderLayout.EAST);
        return header;
    }

    private JPanel buildTable() {
        JPanel table = new JPanel(new BorderLayout());
        table.setBackground(FELT);
        table.setBorder(new EmptyBorder(16, 16, 8, 16));

        JPanel sides = new JPanel(new GridLayout(1, 2, 18, 0));
        sides.setOpaque(false);

        playerCards = newCardRow();
        bankerCards = newCardRow();
        playerTotalLabel = newTotalLabel();
        bankerTotalLabel = newTotalLabel();
        sides.add(buildSide("PLAYER", playerCards, playerTotalLabel));
        sides.add(buildSide("BANKER", bankerCards, bankerTotalLabel));

        resultLabel = new JLabel(" ", SwingConstants.CENTER);
        resultLabel.setForeground(GOLD);
        resultLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 26));
        resultLabel.setBorder(new EmptyBorder(12, 0, 4, 0));
        resultLabel.setPreferredSize(new Dimension(100, 80));

        table.add(sides, BorderLayout.CENTER);
        table.add(resultLabel, BorderLayout.SOUTH);
        return table;
    }

    private JPanel newCardRow() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 14));
        row.setOpaque(false);
        return row;
    }

    private JLabel newTotalLabel() {
        JLabel label = new JLabel("Total: -", SwingConstants.CENTER);
        label.setForeground(Color.WHITE);
        label.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
        label.setBorder(new EmptyBorder(0, 0, 14, 0));
        return label;
    }

    private JPanel buildSide(String name, JPanel cards, JLabel total) {
        JPanel side = new JPanel(new BorderLayout());
        side.setBackground(FELT);
        side.setBorder(new LineBorder(new Color(255, 255, 255, 110), 2, true));
        JLabel heading = new JLabel(name, SwingConstants.CENTER);
        heading.setForeground(GOLD);
        heading.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
        heading.setBorder(new EmptyBorder(12, 0, 0, 0));
        side.add(heading, BorderLayout.NORTH);
        side.add(cards, BorderLayout.CENTER);
        side.add(total, BorderLayout.SOUTH);
        return side;
    }

    private JTabbedPane buildSidePanel() {
        learningArea = newTextArea(true);
        statsArea = newTextArea(true);
        historyArea = newTextArea(false);
        historyArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Learning", new JScrollPane(learningArea));
        tabs.addTab("Statistics", new JScrollPane(statsArea));
        tabs.addTab("History", new JScrollPane(historyArea));
        tabs.setPreferredSize(new Dimension(380, 100));
        return tabs;
    }

    private JTextArea newTextArea(boolean wrap) {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setLineWrap(wrap);
        area.setWrapStyleWord(wrap);
        area.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        area.setMargin(new java.awt.Insets(10, 12, 10, 12));
        return area;
    }

    private JPanel buildControls() {
        JPanel flow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));

        flow.add(new JLabel("Bet on:"));
        ButtonGroup group = new ButtonGroup();
        String[] labels = {"Player  1:1", "Banker  0.95:1", "Tie  8:1"};
        for (int i = 0; i < 3; i++) {
            betButtons[i] = new JToggleButton(labels[i]);
            betButtons[i].setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
            group.add(betButtons[i]);
            flow.add(betButtons[i]);
        }
        betButtons[0].setSelected(true);

        flow.add(new JLabel("   Amount:"));
        amountSpinner = new JSpinner(new SpinnerNumberModel(Bet.MIN_BET, Bet.MIN_BET, Bet.MAX_BET, 10));
        amountSpinner.setPreferredSize(new Dimension(80, 28));
        flow.add(amountSpinner);

        for (int chip : new int[]{10, 50, 100, 250, 500}) {
            JButton chipButton = new JButton(String.valueOf(chip));
            chipButton.setMargin(new java.awt.Insets(4, 8, 4, 8));
            chipButton.addActionListener(e -> amountSpinner.setValue(chip));
            flow.add(chipButton);
        }

        dealButton = new JButton("DEAL");
        dealButton.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        dealButton.setBackground(new Color(200, 150, 20));
        dealButton.setForeground(Color.WHITE);
        dealButton.setPreferredSize(new Dimension(110, 36));
        dealButton.addActionListener(e -> onDeal());
        flow.add(dealButton);

        statusLabel = new JLabel("Choose a bet and press DEAL.");
        statusLabel.setBorder(new EmptyBorder(0, 14, 8, 14));

        JPanel controls = new JPanel(new BorderLayout());
        controls.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.GRAY));
        controls.add(flow, BorderLayout.CENTER);
        controls.add(statusLabel, BorderLayout.SOUTH);
        return controls;
    }

    // ---------------------------------------------------------- game flow

    private void onDeal() {
        if (animating) return;

        if (player.getBalance() < Bet.MIN_BET) {
            int answer = JOptionPane.showConfirmDialog(this,
                    "You don't have enough chips for the minimum bet (" + Bet.MIN_BET + ").\n"
                            + "Get a fresh " + STARTING_BALANCE + " practice chips?",
                    "Out of chips", JOptionPane.YES_NO_OPTION);
            if (answer == JOptionPane.YES_OPTION) {
                player.addChips(STARTING_BALANCE);
                refreshAll();
            }
            return;
        }

        try {
            amountSpinner.commitEdit();
        } catch (java.text.ParseException ignored) {
            // the spinner keeps its last valid value
        }
        int amount = (Integer) amountSpinner.getValue();
        String type = BET_TYPES[0];
        for (int i = 0; i < 3; i++) {
            if (betButtons[i].isSelected()) type = BET_TYPES[i];
        }

        Bet bet;
        try {
            bet = player.placeBet(type, amount);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid bet", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean reshuffled = dealer.prepareShoe();
        BaccaratRound round = new BaccaratRound(dealer);
        round.play();

        clearTable();
        statusLabel.setText((reshuffled ? "New shoe shuffled.  " : "") + "Dealing... " + type + " bet: " + amount + " chips.");
        revealRound(round, bet);
    }

    /** Shows the cards one at a time, then settles the bet. */
    private void revealRound(BaccaratRound round, Bet bet) {
        List<Card> pc = round.getPlayerHand().getCards();
        List<Card> bc = round.getBankerHand().getCards();

        List<Card> order = new ArrayList<>();
        List<Boolean> toPlayer = new ArrayList<>();
        order.add(pc.get(0)); toPlayer.add(true);
        order.add(bc.get(0)); toPlayer.add(false);
        order.add(pc.get(1)); toPlayer.add(true);
        order.add(bc.get(1)); toPlayer.add(false);
        if (pc.size() > 2) { order.add(pc.get(2)); toPlayer.add(true); }
        if (bc.size() > 2) { order.add(bc.get(2)); toPlayer.add(false); }

        animating = true;
        dealButton.setEnabled(false);
        final int[] next = {0};
        dealTimer = new Timer(650, null);
        dealTimer.setInitialDelay(250);
        dealTimer.addActionListener(e -> {
            if (next[0] < order.size()) {
                int i = next[0]++;
                Card card = order.get(i);
                if (toPlayer.get(i)) {
                    playerCards.add(new CardPanel(card));
                    playerSum += card.getBaccaratValue();
                    playerTotalLabel.setText("Total: " + (playerSum % 10));
                } else {
                    bankerCards.add(new CardPanel(card));
                    bankerSum += card.getBaccaratValue();
                    bankerTotalLabel.setText("Total: " + (bankerSum % 10));
                }
                playerCards.revalidate();
                bankerCards.revalidate();
                playerCards.repaint();
                bankerCards.repaint();
            } else {
                dealTimer.stop();
                finishRound(round, bet);
            }
        });
        dealTimer.start();
    }

    private void finishRound(BaccaratRound round, Bet bet) {
        String winner = round.getWinner();
        double net;
        String message;
        if (winner.equals(bet.getBetType())) {
            net = Math.round(bet.calculatePayout() * 100.0) / 100.0;   // polymorphic payout
            player.addChips(net);
            message = "Your " + bet.getBetType() + " bet WON  +" + HumanPlayer.formatChips(net) + " chips";
        } else if (winner.equals("Tie")) {
            net = 0;
            message = "Tie: your " + bet.getBetType() + " bet is returned (push)";
        } else {
            net = -bet.getAmount();
            player.deductChips(bet.getAmount());
            message = "Your " + bet.getBetType() + " bet lost  -" + bet.getAmount() + " chips";
        }

        history.addRecord(new RoundRecord(history.size() + 1, round.getPlayerHand().toString(),
                round.getBankerHand().toString(), round.getPlayerHand().getTotal(),
                round.getBankerHand().getTotal(), winner, bet.getBetType(), bet.getAmount(), net));
        player.clearBet();

        String headline = winner.equals("Tie") ? "TIE" : winner.toUpperCase() + " WINS";
        resultLabel.setText("<html><div style='text-align:center'>" + headline
                + "<br><span style='font-size:15px'>" + message + "</span></div></html>");
        lastReport = "Round #" + history.size() + "\n\n" + round.generateReport();

        String status = "Balance: " + HumanPlayer.formatChips(player.getBalance()) + " chips.";
        if (player.getBalance() < Bet.MIN_BET) {
            status += "  You're out of chips: press DEAL for a refill.";
        }
        statusLabel.setText(status);

        animating = false;
        dealButton.setEnabled(true);
        refreshAll();
    }

    private void clearTable() {
        playerCards.removeAll();
        bankerCards.removeAll();
        playerSum = 0;
        bankerSum = 0;
        playerTotalLabel.setText("Total: -");
        bankerTotalLabel.setText("Total: -");
        resultLabel.setText(" ");
        playerCards.revalidate();
        bankerCards.revalidate();
        repaint();
    }

    // ------------------------------------------------------------ refresh

    private void refreshAll() {
        balanceLabel.setText("Player: " + player.getName() + "   |   Balance: "
                + HumanPlayer.formatChips(player.getBalance()) + " chips");
        shoeLabel.setText("Shoe: " + dealer.cardsRemaining() + " cards");
        statsArea.setText(history.generateReport());
        statsArea.setCaretPosition(0);
        historyArea.setText(history.recentHistory(50));
        historyArea.setCaretPosition(historyArea.getDocument().getLength());
        refreshLearning();
    }

    private void refreshLearning() {
        if (learningMenuItem != null) learningMenuItem.setSelected(learningMode);
        if (!learningMode) {
            learningArea.setText("Learning Mode is OFF.\n\nTurn it on from the Options menu to see why each "
                    + "round played out the way it did.");
        } else if (lastReport.isEmpty()) {
            learningArea.setText("Learning Mode is ON.\n\nPlay a round and this tab will explain every card "
                    + "that was (or wasn't) drawn, and which rule decided it.");
        } else {
            learningArea.setText(lastReport);
        }
        learningArea.setCaretPosition(0);
    }

    // ------------------------------------------------------------ actions

    private void saveProgress() {
        if (storage.save(player, history, learningMode)) {
            statusLabel.setText("Progress saved to " + SAVE_FILE + ".");
        }
    }

    private void newProfile() {
        if (animating) return;
        int answer = JOptionPane.showConfirmDialog(this,
                "Start a new profile? This erases your current balance and history.",
                "New Profile", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) return;
        player = new HumanPlayer(askName(), STARTING_BALANCE);
        history = new RoundHistory();
        lastReport = "";
        clearTable();
        statusLabel.setText("New profile created with " + STARTING_BALANCE + " chips.");
        refreshAll();
    }

    /** Stops any animation and saves progress. Called when the window closes. */
    public void shutdown() {
        if (dealTimer != null) dealTimer.stop();
        storage.save(player, history, learningMode);
    }

    private void exitApp() {
        shutdown();
        java.awt.Window window = SwingUtilities.getWindowAncestor(this);
        if (window != null) window.dispose();
        System.exit(0);
    }

    private void showRules() {
        String text = "CARD VALUES\n"
                + "  Ace = 1, 2-9 = face value, 10/J/Q/K = 0.\n"
                + "  A hand's total is the sum of its cards, keeping only the last digit.\n\n"
                + "NATURAL\n"
                + "  A total of 8 or 9 on the first two cards. The round ends, no cards drawn.\n\n"
                + "PLAYER\n"
                + "  Draws a third card on 0-5, stands on 6-7.\n\n"
                + "BANKER\n"
                + "  If the Player stood: draws on 0-5, stands on 6-7.\n"
                + "  If the Player drew a third card:\n"
                + "    Banker 0-2 : always draws\n"
                + "    Banker 3   : draws unless Player's third card is 8\n"
                + "    Banker 4   : draws if Player's third card is 2-7\n"
                + "    Banker 5   : draws if Player's third card is 4-7\n"
                + "    Banker 6   : draws if Player's third card is 6-7\n"
                + "    Banker 7   : always stands\n\n"
                + "WINNER\n"
                + "  The hand closer to 9 wins. Equal totals are a Tie.\n\n"
                + "PAYOUTS (virtual chips only)\n"
                + "  Player 1:1   |   Banker 0.95:1 (5% commission)   |   Tie 8:1\n"
                + "  On a Tie, Player and Banker bets are returned (push).";
        JTextArea area = new JTextArea(text);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setMargin(new java.awt.Insets(8, 10, 8, 10));
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Baccarat Rules", JOptionPane.PLAIN_MESSAGE);
    }
}
