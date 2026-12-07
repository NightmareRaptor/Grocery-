import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

public class SpriteLoader {
    public static BufferedImage[] loadStrip(String filename, int frameWidth) {
        File file = new File(filename);
        try {
            BufferedImage sheet = ImageIO.read(file);
            int count = sheet.getWidth() / frameWidth;
            BufferedImage[] frames = new BufferedImage[count];

            for (int i = 0; i < count; i++) {
                frames[i] = sheet.getSubimage(i * frameWidth, 0, frameWidth, sheet.getHeight());
            }
            return frames;
        } catch (Exception e) {
            System.out.println("Could not find: " + file.getAbsolutePath());
            return null;
        }
    }
}
