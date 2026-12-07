import java.awt.*;
import java.awt.image.BufferedImage;

public class Slime {
    private BufferedImage[] walkFrames;
    private BufferedImage[] jumpFrames;
    private BufferedImage[] dashFrames;
    private BufferedImage[] chargeFrames;

    private BufferedImage[] currentAnim;
    private int currentFrame = 0;
    private int frameTick = 0;

    private double x = 350;
    private double y = 460;
    private final double groundY = 460;
    private double velocityY = 0;
    private boolean wasInAir = false;
    private int landTimer = 0;

    public boolean leftPressed = false;
    public boolean rightPressed = false;
    public boolean isCharging = false;
    private boolean facingRight = true;
    private boolean dashDirectionRight = true;
    private int dashTimer = 0;
    private int chargePower = 0;
    private int happyWiggleTimer = 0;

    private final int scale = 7;

    public Slime() {
        walkFrames = SpriteLoader.loadStrip("walk.png", 14);
        jumpFrames = SpriteLoader.loadStrip("jump.png", 14);
        dashFrames = SpriteLoader.loadStrip("dash.png", 14);
        chargeFrames = SpriteLoader.loadStrip("charging.png", 14);
        currentAnim = walkFrames;
    }

    public Rectangle getBounds() {
        int drawW = 14 * scale;
        int drawH = 15 * scale;
        return new Rectangle((int) x, (int) y - drawH, drawW, drawH);
    }

    public void triggerHappyBounce() {
        happyWiggleTimer = 25;
        if (y >= groundY) {
            velocityY = -9.0;
        }
    }

    public void jump() {
        if (y >= groundY && !isCharging) {
            velocityY = -14.0;
            landTimer = 0;
        }
    }

    public void startCharge() {
        if (y >= groundY) {
            isCharging = true;
            landTimer = 0;
        }
    }

    public void releaseCharge() {
        if (isCharging) {
            isCharging = false;
            if (y >= groundY) {
                double boost = Math.min(chargePower * 0.3, 6.5);
                velocityY = -14.0 - boost;
            }
            chargePower = 0;
        }
    }

    public void dash() {
        if (dashTimer == 0 && !isCharging) {
            dashTimer = 14;
            landTimer = 0;
            if (leftPressed) facingRight = false;
            if (rightPressed) facingRight = true;
            dashDirectionRight = facingRight;
        }
    }

    public void update(int screenWidth) {
        if (happyWiggleTimer > 0) happyWiggleTimer--;

        if (dashTimer > 0) {
            dashTimer--;
            x += dashDirectionRight ? 11.0 : -11.0;
        } else if (!isCharging) {
            if (leftPressed) {
                x -= 5.0;
                facingRight = false;
            }
            if (rightPressed) {
                x += 5.0;
                facingRight = true;
            }
        }

        int spriteWidth = 14 * scale;
        if (x < 15) x = 15;
        if (x > screenWidth - spriteWidth - 15) x = screenWidth - spriteWidth - 15;

        y += velocityY;
        if (y < groundY) {
            velocityY += 0.7;
            wasInAir = true;
        } else {
            y = groundY;
            velocityY = 0;
            if (wasInAir) {
                wasInAir = false;
                landTimer = 7;
            }
        }

        if (landTimer > 0) landTimer--;
        updateAnimation();
    }

    private void setAnimation(BufferedImage[] nextAnim) {
        if (nextAnim != null && currentAnim != nextAnim) {
            currentAnim = nextAnim;
            currentFrame = 0;
            frameTick = 0;
        }
    }

    private void updateAnimation() {
        if ((isCharging || happyWiggleTimer > 0) && chargeFrames != null) {
            setAnimation(chargeFrames);
            if (isCharging) chargePower++;
            frameTick++;
            if (frameTick >= 6) {
                currentFrame = (currentFrame + 1) % currentAnim.length;
                frameTick = 0;
            }
        } else if (dashTimer > 0 && dashFrames != null) {
            setAnimation(dashFrames);
            currentFrame = (dashTimer > 10) ? 0 : Math.min(1, currentAnim.length - 1);
        } else if (y < groundY && jumpFrames != null) {
            setAnimation(jumpFrames);
            int maxIdx = currentAnim.length - 1;
            if (velocityY < -8) currentFrame = Math.min(1, maxIdx);
            else if (velocityY < -2) currentFrame = Math.min(2, maxIdx);
            else if (velocityY < 3) currentFrame = Math.min(3, maxIdx);
            else currentFrame = maxIdx;
        } else if (landTimer > 0 && jumpFrames != null) {
            setAnimation(jumpFrames);
            currentFrame = currentAnim.length - 1;
        } else if (walkFrames != null) {
            setAnimation(walkFrames);
            boolean isMoving = leftPressed || rightPressed;
            frameTick++;
            int speed = isMoving ? 9 : 25;
            if (frameTick >= speed) {
                currentFrame = (currentFrame + 1) % currentAnim.length;
                frameTick = 0;
            }
        }

        if (currentAnim != null && currentFrame >= currentAnim.length) {
            currentFrame = 0;
        }
    }

    public void draw(Graphics2D g2, PetStats stats) {
        if (currentAnim == null || currentAnim.length == 0) return;

        int safeFrame = Math.min(currentFrame, currentAnim.length - 1);
        BufferedImage img = currentAnim[safeFrame];
        int drawW = 14 * scale;
        int drawH = 15 * scale;
        int drawX = (int) x;
        int drawY = (int) y - drawH;

        if (!facingRight) {
            g2.drawImage(img, drawX, drawY, drawW, drawH, null);
        } else {
            g2.drawImage(img, drawX + drawW, drawY, -drawW, drawH, null);
        }

        if (happyWiggleTimer > 0) {
            g2.setColor(new Color(240, 65, 110));
            g2.setFont(new Font("SansSerif", Font.BOLD, 22));
            g2.drawString("\u2665", drawX + 38, drawY - 10 - (25 - happyWiggleTimer));
        } else if (stats.hunger < 30 || stats.thirst < 30) {
            String alert = (stats.hunger <= stats.thirst) ? "Hungry! (Press 1)" : "Thirsty! (Press 2)";
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(drawX - 10, drawY - 38, 120, 26, 12, 12);
            g2.setColor(new Color(60, 75, 90));
            g2.drawRoundRect(drawX - 10, drawY - 38, 120, 26, 12, 12);
            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            g2.drawString(alert, drawX - 2, drawY - 21);
        }
    }
}
