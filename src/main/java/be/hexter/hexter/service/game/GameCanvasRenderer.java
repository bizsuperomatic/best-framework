package be.hexter.hexter.service.game;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Map;

import javax.imageio.ImageIO;

import org.springframework.stereotype.Component;

@Component
class GameCanvasRenderer {

    static final int WIDTH = 960;
    static final int HEIGHT = 540;
    private static final int BUTTON_X = 338;
    private static final int BUTTON_Y = 442;
    private static final int BUTTON_WIDTH = 284;
    private static final int BUTTON_HEIGHT = 62;

    private static final Map<String, Color> SYMBOL_COLORS = Map.of(
            "SUN", new Color(255, 190, 62),
            "MOON", new Color(150, 193, 255),
            "STAR", new Color(255, 225, 118),
            "GEM", new Color(81, 233, 207),
            "COMET", new Color(231, 125, 255));

    byte[] render(GameFrame frame) {
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            drawBackground(graphics);
            drawHeader(graphics, frame);
            drawReels(graphics, frame);
            drawStatus(graphics, frame);
            drawSpinButton(graphics, frame);
        } finally {
            graphics.dispose();
        }

        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            if (!ImageIO.write(image, "png", output)) {
                throw new IllegalStateException("No PNG image writer is available");
            }
            return output.toByteArray();
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to encode the game frame", exception);
        }
    }

    static boolean isSpinButtonHit(double x, double y) {
        double pixelX = x * WIDTH;
        double pixelY = y * HEIGHT;
        return pixelX >= BUTTON_X && pixelX <= BUTTON_X + BUTTON_WIDTH
                && pixelY >= BUTTON_Y && pixelY <= BUTTON_Y + BUTTON_HEIGHT;
    }

    private void drawBackground(Graphics2D graphics) {
        graphics.setPaint(new GradientPaint(0, 0, new Color(9, 15, 35),
                WIDTH, HEIGHT, new Color(32, 19, 57)));
        graphics.fillRect(0, 0, WIDTH, HEIGHT);

        for (int index = 0; index < 72; index++) {
            int x = (index * 127 + 31) % WIDTH;
            int y = (index * 83 + 19) % HEIGHT;
            int alpha = 35 + (index * 17 % 120);
            graphics.setColor(new Color(190, 218, 255, alpha));
            graphics.fillOval(x, y, index % 4 == 0 ? 3 : 2, index % 4 == 0 ? 3 : 2);
        }

        graphics.setColor(new Color(255, 197, 91, 24));
        graphics.fillOval(370, 110, 220, 220);
    }

    private void drawHeader(Graphics2D graphics, GameFrame frame) {
        graphics.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        graphics.setColor(new Color(112, 235, 220));
        graphics.drawString("HEXTER  /  SOLAR REELS", 42, 48);

        graphics.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        graphics.setColor(new Color(169, 180, 207));
        graphics.drawString("SERVER-RENDERED GAME", 43, 68);

        graphics.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        graphics.setColor(new Color(244, 215, 160));
        graphics.drawString("CREDITS", 752, 40);
        graphics.setFont(new Font(Font.MONOSPACED, Font.BOLD, 24));
        graphics.setColor(Color.WHITE);
        graphics.drawString(String.format("%,d", frame.credits()), 752, 69);
    }

    private void drawReels(Graphics2D graphics, GameFrame frame) {
        String[] symbols = frame.symbols();
        int[] positions = { 210, 400, 590 };
        for (int index = 0; index < positions.length; index++) {
            int x = positions[index];
            graphics.setColor(new Color(4, 8, 24, 200));
            graphics.fill(new RoundRectangle2D.Double(x + 5, 151, 160, 174, 22, 22));

            graphics.setPaint(new GradientPaint(x, 155, new Color(34, 43, 75),
                    x + 160, 320, new Color(17, 24, 48)));
            graphics.fill(new RoundRectangle2D.Double(x, 145, 160, 174, 22, 22));
            graphics.setStroke(new BasicStroke(2f));
            graphics.setColor(new Color(96, 222, 209, 180));
            graphics.draw(new RoundRectangle2D.Double(x, 145, 160, 174, 22, 22));

            Color symbolColor = SYMBOL_COLORS.getOrDefault(symbols[index], Color.WHITE);
            graphics.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 23));
            graphics.setColor(symbolColor);
            int textWidth = graphics.getFontMetrics().stringWidth(symbols[index]);
            graphics.drawString(symbols[index], x + (160 - textWidth) / 2, 242);
            graphics.setColor(new Color(228, 235, 255, 120));
            graphics.drawLine(x + 24, 262, x + 136, 262);
        }
    }

    private void drawStatus(Graphics2D graphics, GameFrame frame) {
        graphics.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
        graphics.setColor(new Color(220, 226, 246));
        int textWidth = graphics.getFontMetrics().stringWidth(frame.status());
        graphics.drawString(frame.status(), (WIDTH - textWidth) / 2, 376);
        graphics.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        graphics.setColor(new Color(157, 167, 193));
        String creditsNote = "Virtual credits only  •  Each spin costs 10 credits";
        int noteWidth = graphics.getFontMetrics().stringWidth(creditsNote);
        graphics.drawString(creditsNote, (WIDTH - noteWidth) / 2, 402);
    }

    private void drawSpinButton(Graphics2D graphics, GameFrame frame) {
        Color top = frame.spinning() ? new Color(92, 102, 125)
                : frame.spinHovered() ? new Color(255, 210, 112) : new Color(226, 160, 66);
        Color bottom = frame.spinning() ? new Color(61, 69, 92)
                : frame.spinHovered() ? new Color(247, 152, 74) : new Color(176, 89, 61);
        graphics.setPaint(new GradientPaint(BUTTON_X, BUTTON_Y, top,
                BUTTON_X, BUTTON_Y + BUTTON_HEIGHT, bottom));
        graphics.fill(new RoundRectangle2D.Double(BUTTON_X, BUTTON_Y,
                BUTTON_WIDTH, BUTTON_HEIGHT, 22, 22));
        graphics.setStroke(new BasicStroke(2f));
        graphics.setColor(new Color(255, 236, 190, 210));
        graphics.draw(new RoundRectangle2D.Double(BUTTON_X, BUTTON_Y,
                BUTTON_WIDTH, BUTTON_HEIGHT, 22, 22));

        String label = frame.spinning() ? "SPINNING…" : "SPIN  ·  10 CREDITS";
        graphics.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 19));
        graphics.setColor(new Color(30, 21, 36));
        int textWidth = graphics.getFontMetrics().stringWidth(label);
        graphics.drawString(label, BUTTON_X + (BUTTON_WIDTH - textWidth) / 2, BUTTON_Y + 38);
    }
}

record GameFrame(int credits, String[] symbols, String status, boolean spinning, boolean spinHovered) {
}
