import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/** Draws one playing card (rank in the corners, suit symbol in the middle). */
public class CardPanel extends JPanel {
    private final Card card;

    public CardPanel(Card card) {
        this.card = card;
        setOpaque(false);
        setPreferredSize(new Dimension(76, 108));
    }

    private static String suitSymbol(String suit) {
        switch (suit) {
            case "H": return "\u2665";
            case "D": return "\u2666";
            case "C": return "\u2663";
            default:  return "\u2660";
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth() - 4, h = getHeight() - 4;
        g2.setColor(new Color(0, 0, 0, 60));
        g2.fillRoundRect(4, 4, w, h, 12, 12);              // soft shadow
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(1, 1, w, h, 12, 12);
        g2.setColor(new Color(150, 150, 150));
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawRoundRect(1, 1, w, h, 12, 12);

        boolean red = card.getSuit().equals("H") || card.getSuit().equals("D");
        g2.setColor(red ? new Color(200, 30, 30) : new Color(25, 25, 25));

        String rank = card.getRank();
        String suit = suitSymbol(card.getSuit());

        Font rankFont = new Font(Font.SANS_SERIF, Font.BOLD, 17);
        g2.setFont(rankFont);
        g2.drawString(rank, 7, 21);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(rank, w - fm.stringWidth(rank) - 5, h - 8);

        Font suitFont = new Font(Font.SANS_SERIF, Font.PLAIN, 40);
        g2.setFont(suitFont);
        fm = g2.getFontMetrics();
        g2.drawString(suit, (w - fm.stringWidth(suit)) / 2 + 1, h / 2 + fm.getAscent() / 3);

        g2.dispose();
    }
}
