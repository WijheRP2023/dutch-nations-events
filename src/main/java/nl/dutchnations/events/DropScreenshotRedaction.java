package nl.dutchnations.events;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.List;

final class DropScreenshotRedaction
{
    private static final int PADDING = 8;
    private static final int FOOTER_HEIGHT = 69;

    static BufferedImage redact(Image frame, Dimension canvas, List<Rectangle> chatAreas,
        String player, String item, int quantity, String time)
    {
        int width = frame.getWidth(null);
        int height = frame.getHeight(null);
        if (width <= 0 || height <= 0 || canvas == null || canvas.width <= 0 || canvas.height <= 0
            || chatAreas.isEmpty()) return null;

        Rectangle viewport = new Rectangle(canvas);
        for (Rectangle area : chatAreas)
        {
            if (area == null || area.isEmpty() || !viewport.intersects(area)) return null;
        }

        return render(frame, canvas.height, chatAreas, player, item, quantity, time);
    }

    static BufferedImage withDropDetails(Image frame, String player, String item, int quantity, String time)
    {
        return render(frame, frame.getHeight(null), List.of(), player, item, quantity, time);
    }

    private static BufferedImage render(Image frame, int canvasHeight, List<Rectangle> chatAreas,
        String player, String item, int quantity, String time)
    {
        int width = frame.getWidth(null);
        int height = frame.getHeight(null);
        BufferedImage result = new BufferedImage(width, height + FOOTER_HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = result.createGraphics();
        try
        {
            if (!graphics.drawImage(frame, 0, 0, null)) return null;
            graphics.setColor(Color.BLACK);
            for (Rectangle area : chatAreas)
            {
                // Cover the full horizontal band, including text that extends beyond the widget.
                double scale = (double) height / canvasHeight;
                int top = (int) Math.floor((area.getMinY() - PADDING) * scale);
                int bottom = (int) Math.ceil((area.getMaxY() + PADDING) * scale);
                graphics.fillRect(0, Math.max(0, top), width, Math.min(height, bottom) - Math.max(0, top));
            }
            graphics.fillRect(0, height, width, FOOTER_HEIGHT);
            graphics.setColor(Color.WHITE);
            graphics.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
            graphics.drawString(chatAreas.isEmpty() ? "Dutch Nation Events | Chat kan zichtbaar zijn"
                : "Dutch Nation Events | Chat afgedekt", PADDING, height + 18);
            graphics.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
            graphics.drawString(player + " | " + time + " (Nederlandse tijd)", PADDING, height + 39);
            graphics.drawString(quantity + " × " + item, PADDING, height + 58);
            return result;
        }
        finally
        {
            graphics.dispose();
        }
    }

    private DropScreenshotRedaction() {}
}
