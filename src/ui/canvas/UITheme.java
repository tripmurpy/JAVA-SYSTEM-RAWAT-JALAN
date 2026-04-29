package ui.canvas;

import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;

/**
 * Design tokens matching Stitch UI exactly.
 * Retro Nokia pixel style: warm beige background, black text, bordered cards.
 */
public class UITheme {

    // ---- COLORS (Stitch J2ME Legacy Theme) ----
    public static final int COLOR_BG         = 0xF4F4F2;  // surface
    public static final int COLOR_CARD_BG    = 0xF4F4F2;  // surface
    public static final int COLOR_BORDER     = 0x000000;  // outline / primary
    public static final int COLOR_TEXT       = 0x1B1B1B;  // on-surface
    public static final int COLOR_TEXT_LIGHT = 0x4C4546;  // on-surface-variant
    public static final int COLOR_TEXT_DIM   = 0x7E7576;  // outline
    public static final int COLOR_SELECT     = 0x3D5F91;  // secondary (selection color)
    public static final int COLOR_WHITE      = 0xFFFFFF;
    public static final int COLOR_BLACK      = 0x000000;

    // Status badge colors
    public static final int COLOR_BLUE        = 0x3D5F91;  // secondary
    public static final int COLOR_YELLOW      = 0xA3C5FD;  // secondary-container
    public static final int COLOR_GREEN       = 0x5577AA;  // muted blue
    public static final int COLOR_RED         = 0xBA1A1A;  // error

    // Command bar
    public static final int COLOR_CMD_BG      = 0xF9F9F9;
    public static final int COLOR_CMD_BORDER  = 0x000000;
    public static final int COLOR_CMD_TEXT    = 0x1B1B1B;

    // Title bar
    public static final int COLOR_TITLE_BG    = 0x000000;  // solid black as per design md
    public static final int COLOR_TITLE_BORDER = 0x000000;
    public static final int COLOR_TITLE_TEXT  = 0xFFFFFF;  // white text on black header

    // ---- FONTS ----
    public static final Font FONT_TITLE = Font.getFont(
        Font.FACE_SYSTEM, Font.STYLE_BOLD, Font.SIZE_MEDIUM);
    public static final Font FONT_LARGE_BOLD = Font.getFont(
        Font.FACE_SYSTEM, Font.STYLE_BOLD, Font.SIZE_LARGE);
    public static final Font FONT_BODY = Font.getFont(
        Font.FACE_SYSTEM, Font.STYLE_PLAIN, Font.SIZE_MEDIUM);
    public static final Font FONT_BODY_BOLD = Font.getFont(
        Font.FACE_SYSTEM, Font.STYLE_BOLD, Font.SIZE_MEDIUM);
    public static final Font FONT_SMALL = Font.getFont(
        Font.FACE_SYSTEM, Font.STYLE_PLAIN, Font.SIZE_SMALL);
    public static final Font FONT_SMALL_BOLD = Font.getFont(
        Font.FACE_SYSTEM, Font.STYLE_BOLD, Font.SIZE_SMALL);
    public static final Font FONT_MONO = Font.getFont(
        Font.FACE_MONOSPACE, Font.STYLE_PLAIN, Font.SIZE_MEDIUM);
    public static final Font FONT_MONO_BOLD = Font.getFont(
        Font.FACE_MONOSPACE, Font.STYLE_BOLD, Font.SIZE_MEDIUM);

    // ---- SPACING ----
    public static final int PAD          = 8;   // 8px margin
    public static final int PAD_SMALL    = 4;   // 4px rhythmic unit
    public static final int PAD_LARGE    = 16;
    public static final int CARD_PAD     = 8;
    public static final int BORDER_WIDTH = 1;
    public static final int CMD_HEIGHT   = 24;  // soft-key height
    public static final int TITLE_HEIGHT = 28;  // header height
    public static final int CARD_RADIUS  = 0;   // sharp corners

    // ---- HELPER DRAWING METHODS ----

    /**
     * Draw the title bar exactly like Stitch: centered text, dark border bottom.
     */
    public static int drawTitleBar(Graphics g, int w, String title) {
        int h = TITLE_HEIGHT;
        // Background
        g.setColor(COLOR_TITLE_BG);
        g.fillRect(0, 0, w, h);
        // Border bottom
        g.setColor(COLOR_TITLE_BORDER);
        g.drawLine(0, h - 1, w, h - 1);
        // Title text centered
        g.setFont(FONT_TITLE);
        g.setColor(COLOR_TITLE_TEXT);
        g.drawString(title, w / 2, (h - FONT_TITLE.getHeight()) / 2,
            Graphics.TOP | Graphics.HCENTER);
        return h;
    }

    /**
     * Draw command bar at bottom with two commands.
     */
    public static void drawCommandBar(Graphics g, int w, int screenH,
                                       String leftCmd, String rightCmd) {
        int y = screenH - CMD_HEIGHT;

        // Background
        g.setColor(COLOR_CMD_BG);
        g.fillRect(0, y, w, CMD_HEIGHT);
        // Top border
        g.setColor(COLOR_CMD_BORDER);
        g.drawLine(0, y, w, y);

        g.setFont(FONT_BODY_BOLD);
        int textY = y + (CMD_HEIGHT - FONT_BODY_BOLD.getHeight()) / 2;

        g.setColor(COLOR_CMD_TEXT);

        // Left command
        if (leftCmd != null && leftCmd.length() > 0) {
            g.drawString(leftCmd, PAD, textY, Graphics.TOP | Graphics.LEFT);
        }

        // Right command
        if (rightCmd != null && rightCmd.length() > 0) {
            g.drawString(rightCmd, w - PAD, textY, Graphics.TOP | Graphics.RIGHT);
        }
    }

    /**
     * Draw a bordered card rectangle (Stitch style).
     * Returns the card interior Y for content placement.
     */
    public static void drawCard(Graphics g, int x, int y, int w, int h) {
        // Card background
        g.setColor(COLOR_CARD_BG);
        g.fillRect(x, y, w, h);
        // Border
        g.setColor(COLOR_BORDER);
        g.drawRect(x, y, w, h);
    }

    /**
     * Draw a selectable bordered item (like list items in Stitch).
     * Highlighted version has inverted colors.
     */
    public static void drawSelectableItem(Graphics g, int x, int y, int w, int h,
                                           String text, boolean selected) {
        if (selected) {
            g.setColor(COLOR_SELECT);
            g.fillRect(x, y, w, h);
            g.setColor(COLOR_WHITE);
        } else {
            g.setColor(COLOR_CARD_BG);
            g.fillRect(x, y, w, h);
            g.setColor(COLOR_BORDER);
            g.drawRect(x, y, w, h);
            g.setColor(COLOR_TEXT);
        }
        g.setFont(FONT_BODY_BOLD);
        int textY = y + (h - FONT_BODY_BOLD.getHeight()) / 2;
        g.drawString(text, x + CARD_PAD, textY, Graphics.TOP | Graphics.LEFT);
    }

    /**
     * Draw a status badge (colored rectangle with text).
     */
    public static void drawStatusBadge(Graphics g, int x, int y,
                                        String status) {
        int color;
        if ("Diperiksa".equals(status) || "Periksa".equals(status) || "Proses".equals(status)) {
            color = COLOR_BLUE;
        } else if ("Menunggu".equals(status) || "Belum".equals(status)) {
            color = COLOR_YELLOW;
        } else if ("Selesai".equals(status) || "Siap".equals(status) || "Lunas".equals(status)) {
            color = COLOR_GREEN;
        } else {
            color = COLOR_RED;
        }

        g.setFont(FONT_SMALL);
        String label = "Status: " + status;
        int tw = FONT_SMALL.stringWidth(label) + 8;
        int th = FONT_SMALL.getHeight() + 4;

        g.setColor(color);
        g.fillRect(x, y, tw, th);
        g.setColor(COLOR_BORDER);
        g.drawRect(x, y, tw, th);
        g.setColor(COLOR_WHITE);
        if (color == COLOR_YELLOW) {
            g.setColor(COLOR_TEXT); // black text on yellow for contrast
        }
        g.drawString(label, x + 4, y + 2, Graphics.TOP | Graphics.LEFT);
    }

    /**
     * Draw a horizontal divider line.
     */
    public static void drawDivider(Graphics g, int x, int y, int w) {
        g.setColor(COLOR_BORDER);
        g.drawLine(x, y, x + w, y);
    }

    /**
     * Fill the entire screen with background color.
     */
    public static void fillBackground(Graphics g, int w, int h) {
        g.setColor(COLOR_BG);
        g.fillRect(0, 0, w, h);
    }
}
