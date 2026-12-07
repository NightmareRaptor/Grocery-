import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

public class Item {
    public enum Type { APPLE, WATER }

    public Type type;
    public double x, y;
    private double velocityY = 0;
    private final double groundY = 460;
    private final int size = 44;
    private static BufferedImage appleImg;

    public Item(Type type, double x) {
        this.type = type;
        this.x = x;
        this.y = 90;

        if (appleImg == null && type == Type.APPLE) {
            try {
                appleImg = ImageIO.read(new File("apple.png"));
            } catch (Exception e) {
                System.out.println("Could not find apple.png in project folder!");
            }
        }
    }

    public void update() {
        if (y < groundY) {
            velocityY += 0.55;
            y += velocityY;
            if (y >= groundY) {
                y = groundY;
                if (Math.abs(velocityY) > 3.5) {
                    velocityY = -velocityY * 0.45;
                } else {
                    velocityY = 0;
                }
            }
        }
    }

    public Rectangle getBounds() {
        return new Rectangle((int) x, (int) (y - size), size, size);
    }

    public void draw(Graphics2D g2) {
        int drawY = (int) (y - size);
        if (type == Type.APPLE) {
            if (appleImg != null) {
                g2.drawImage(appleImg, (int) x, drawY, size, size, null);
            } else {
                g2.setColor(Color.RED);
                g2.fillOval((int) x + 4, drawY + 6, size - 8, size - 8);
            }
        } else {
            g2.setColor(new Color(65, 175, 255));
            g2.fillOval((int) x + 8, drawY + 12, 28, 28);
            int[] px = {(int) x + 22, (int) x + 9, (int) x + 35};
            int[] py = {drawY + 2, drawY + 22, drawY + 22};
            g2.fillPolygon(px, py, 3);
            g2.setColor(new Color(200, 240, 255));
            g2.fillOval((int) x + 14, drawY + 18, 7, 7);
        }
    }
}
