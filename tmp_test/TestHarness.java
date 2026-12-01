import ecowarrior.audio.AudioSynthesizer;
import ecowarrior.view.IsometricRenderer;
import ecowarrior.entity.BunkerType;
import ecowarrior.entity.Bunker;
import ecowarrior.entity.Destroyer;
import ecowarrior.entity.Fire;
import ecowarrior.entity.Particle;
import ecowarrior.model.RankTier;
import ecowarrior.model.GameState;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.Color;

public class TestHarness {
    public static void main(String[] args) throws Exception {
        // 1. Audio pipeline
        byte[] menu = AudioSynthesizer.generateMenuBGM();
        byte[] game = AudioSynthesizer.generateGameBGM();
        byte[] water = AudioSynthesizer.generateWaterShootSFX();
        byte[] ext = AudioSynthesizer.generateExtinguishSFX();
        byte[] hit = AudioSynthesizer.generateDestroyerHitSFX();
        byte[] click = AudioSynthesizer.generateClickSFX();
        System.out.println("MENU BGM samples: " + menu.length);
        System.out.println("GAME BGM samples: " + game.length);
        System.out.println("WATER SFX samples: " + water.length);
        System.out.println("EXTINGUISH SFX samples: " + ext.length);
        System.out.println("HIT SFX samples: " + hit.length);
        System.out.println("CLICK SFX samples: " + click.length);

        File audDir = new File("out_test_audios");
        audDir.mkdirs();
        writeWav(menu, new File(audDir, "bgm_menu.wav"));
        writeWav(game, new File(audDir, "bgm_game.wav"));
        writeWav(water, new File(audDir, "sfx_water.wav"));
        writeWav(ext, new File(audDir, "sfx_extinguish.wav"));
        writeWav(hit, new File(audDir, "sfx_hit.wav"));
        writeWav(click, new File(audDir, "sfx_click.wav"));

        // 2. Graphics pipeline (headless)
        BufferedImage scene = new BufferedImage(760, 520, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = scene.createGraphics();
        IsometricRenderer.renderIsometricTerrain(g, 760, 520);
        IsometricRenderer.render3DDestroyerBunker(g, 60, 600);
        IsometricRenderer.render3DEcoWarriorBunker(g, 600, 600);
        Fire fire = new Fire(380, 220);
        IsometricRenderer.render3DFire(g, fire);
        IsometricRenderer.render3DTargetReticle(g, 380, 220, null);
        g.dispose();
        File sceneFile = new File("out_test_imgs", "test_scene.png");
        sceneFile.getParentFile().mkdirs();
        ImageIO.write(scene, "png", sceneFile);

        // 3. Pixel font test
        BufferedImage fontImg = new BufferedImage(760, 120, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = fontImg.createGraphics();
        g2.setColor(Color.WHITE);
        IsometricRenderer.PixelFont.drawString(g2, 20, 10, "ECO WARRIOR 123", Color.YELLOW);
        g2.dispose();
        File fontFile = new File("out_test_imgs", "test_font.png");
        ImageIO.write(fontImg, "png", fontFile);

        // 4. GameState + entity sanity check
        GameState gs = new GameState("TestPlayer", new ecowarrior.model.Achievement("TestPlayer", 100, 5, 20));
        System.out.println("RankTier test: " + gs.getRankTier().getDisplayName());

        System.out.println("ALL TESTS DONE OK");
    }

    private static void writeWav(byte[] data, File f) throws Exception {
        java.nio.file.Files.write(f.toPath(), data);
        System.out.println("Wrote " + f.getAbsolutePath() + " (" + data.length + " bytes)");
    }
}
