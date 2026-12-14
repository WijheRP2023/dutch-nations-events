package nl.dutchnations.events;

import java.awt.Dimension;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.List;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

public class DropScreenshotRedactionTest
{
    @Test
    public void masksChatAndSplitPrivateMessagesInScaledCapture()
    {
        BufferedImage frame = new BufferedImage(600, 400, BufferedImage.TYPE_INT_RGB);
        frame.setRGB(580, 320, 0xFFFF00FF);
        frame.setRGB(580, 240, 0xFFFF00FF);
        frame.setRGB(580, 40, 0xFFFF00FF);

        BufferedImage result = DropScreenshotRedaction.redact(frame, new Dimension(300, 200),
            List.of(new Rectangle(0, 150, 200, 50), new Rectangle(0, 115, 150, 10)),
            "Speler", "Eventdrop", 1, "14-12-2026 20:00");

        assertNotNull(result);
        assertEquals(0xFF000000, result.getRGB(580, 320));
        assertEquals(0xFF000000, result.getRGB(580, 240));
        assertEquals(0xFFFF00FF, result.getRGB(580, 40));
        assertEquals(0xFFFF00FF, frame.getRGB(580, 320));
    }

    @Test
    public void rejectsUnknownOrInvalidChatGeometry()
    {
        BufferedImage frame = new BufferedImage(600, 400, BufferedImage.TYPE_INT_RGB);
        Dimension canvas = new Dimension(300, 200);
        assertNull(DropScreenshotRedaction.redact(frame, canvas, List.of(), "Speler", "Drop", 1, "20:00"));
        assertNull(DropScreenshotRedaction.redact(frame, canvas,
            List.of(new Rectangle(0, 250, 200, 50)), "Speler", "Drop", 1, "20:00"));
    }
}
