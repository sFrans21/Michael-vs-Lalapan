package UI;

import javax.swing.*;
import java.awt.*;

public class DeckButton extends JButton {

    public boolean isCooldown = false;
    public boolean isUnaffordable = false;
    // Share of the cooldown still to go (1 = just used, 0 = ready).
    public float cooldownLeft = 0;

    public DeckButton(Icon icon) {
        super(icon);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (isCooldown) {
            // Dark curtain that shrinks from the bottom up as the card recharges.
            g.setColor(new Color(0, 0, 0, 140));
            g.fillRect(0, 0, getWidth(), (int) Math.ceil(getHeight() * Math.min(1, Math.max(0.05f, cooldownLeft))));
        }
        if (isUnaffordable) {
            g.setColor(new Color(220, 0, 0, 90));
            g.fillRect(0, 0, getWidth(), getHeight());
        }
    }
}
