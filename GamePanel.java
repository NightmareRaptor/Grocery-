import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;

public class GamePanel extends JPanel {
    private final Slime slime;
    private final PetStats stats;
    private final ArrayList<Item> items = new ArrayList<>();
    private final Random random = new Random();

    public GamePanel() {
        setFocusable(true);
        setBackground(new Color(225, 242, 255));
        slime = new Slime();
        stats = new PetStats();

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                if (slime.getBounds().contains(e.getPoint())) {
                    stats.petSlime();
                    slime.triggerHappyBounce();
                }
            }
        });

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                int key = e.getKeyCode();

                if (key == KeyEvent.VK_A || key == KeyEvent.VK_LEFT) slime.leftPressed = true;
                if (key == KeyEvent.VK_D || key == KeyEvent.VK_RIGHT) slime.rightPressed = true;
                if (key == KeyEvent.VK_W || key == KeyEvent.VK_UP || key == KeyEvent.VK_SPACE) slime.jump();
                if (key == KeyEvent.VK_S || key == KeyEvent.VK_DOWN) slime.startCharge();
                if (key == KeyEvent.VK_SHIFT) slime.dash();

                if (key == KeyEvent.VK_1) {
                    int spawnX = 80 + random.nextInt(600);
                    items.add(new Item(Item.Type.APPLE, spawnX));
                }
                if (key == KeyEvent.VK_2) {
                    int spawnX = 80 + random.nextInt(600);
                    items.add(new Item(Item.Type.WATER, spawnX));
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {
                int key = e.getKeyCode();
                if (key == KeyEvent.VK_A || key == KeyEvent.VK_LEFT) slime.leftPressed = false;
                if (key == KeyEvent.VK_D || key == KeyEvent.VK_RIGHT) slime.rightPressed = false;
                if (key == KeyEvent.VK_S || key == KeyEvent.VK_DOWN) slime.releaseCharge();
            }
        });

        new Timer(16, e -> {
            stats.update();
            slime.update(getWidth());
            updateItems();
            repaint();
        }).start();
    }

    private void updateItems() {
        Iterator<Item> it = items.iterator();
        while (it.hasNext()) {
            Item item = it.next();
            item.update();

            if (slime.getBounds().intersects(item.getBounds())) {
                if (item.type == Item.Type.APPLE) {
                    stats.eatApple();
                } else {
                    stats.drinkWater();
                }
                slime.triggerHappyBounce();
                it.remove();
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        g2.setColor(new Color(115, 185, 95));
        g2.fillRect(0, 460, getWidth(), getHeight() - 460);

        g2.setColor(new Color(60, 80, 100));
        g2.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2.drawString("Move: WASD/Arrows | Dash: Shift | [1] Drop Apple | [2] Drop Water | Click Slime: Pet", 20, 24);

        stats.draw(g2);

        for (Item item : items) {
            item.draw(g2);
        }

        slime.draw(g2, stats);
    }
}
