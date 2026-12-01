import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import ecowarrior.view.IsometricRenderer;

public class TestFontImg {
    public static void main(String[] args) throws Exception {
        int W = 480, H = 60;
        BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, W, H);
        g.setColor(Color.WHITE);
        IsometricRenderer.PixelFont.drawString(g, 8, 8, "ECO WARRIOR 123", Color.YELLOW);
        IsometricRenderer.PixelFont.drawString(g, 8, 24, "RANK: RANGER RECRUIT", Color.GREEN);
        g.dispose();
        File out = new File("tmp_test/img_font.png");
        ImageIO.write(img, "png", out);
        System.out.println("Wrote " + out.getAbsolutePath());
    }
}
