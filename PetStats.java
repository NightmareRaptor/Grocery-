import java.awt.*;

public class PetStats {
    public int hunger = 65;
    public int thirst = 75;
    public int happiness = 80;
    private int decayTick = 0;

    public void update() {
        decayTick++;
        if (decayTick >= 180) {
            decayTick = 0;
            hunger = Math.max(0, hunger - 2);
            thirst = Math.max(0, thirst - 3);
            int happyLoss = (hunger < 25 || thirst < 25) ? 3 : 1;
            happiness = Math.max(0, happiness - happyLoss);
        }
    }

    public void eatApple() {
        hunger = Math.min(100, hunger + 25);
        happiness = Math.min(100, happiness + 5);
    }

    public void drinkWater() {
        thirst = Math.min(100, thirst + 30);
    }

    public void petSlime() {
        happiness = Math.min(100, happiness + 10);
    }

    public void draw(Graphics2D g2) {
        drawBar(g2, "Hunger", hunger, 20, 48, new Color(220, 70, 70));
        drawBar(g2, "Thirst", thirst, 200, 48, new Color(65, 165, 245));
        drawBar(g2, "Happy", happiness, 380, 48, new Color(245, 185, 50));
    }

    private void drawBar(Graphics2D g2, String label, int value, int x, int y, Color fill) {
        g2.setFont(new Font("SansSerif", Font.BOLD, 13));
        g2.setColor(new Color(45, 55, 70));
        g2.drawString(label + ": " + value + "%", x, y - 5);

        g2.setColor(new Color(200, 215, 230));
        g2.fillRoundRect(x, y, 150, 16, 8, 8);

        g2.setColor(fill);
        int fillWidth = (int) (150 * (value / 100.0));
        g2.fillRoundRect(x, y, fillWidth, 16, 8, 8);

        g2.setColor(new Color(70, 85, 100));
        g2.drawRoundRect(x, y, 150, 16, 8, 8);
    }
}
