package ui.canvas;

import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;

/**
 * Design tokens matching Stitch UI exactly.
 * Retro Nokia pixel style: warm beige background, black text, bordered cards.
 */
public class UITheme {

    // ---- COLORS (Stitch Palette) ----
    public static final int COLOR_BG         = 0xD8D4C4;  // warm beige background
    public static final int COLOR_CARD_BG    = 0xE8E4D8;  // lighter card fill
    public static final int COLOR_BORDER     = 0x2A2A2A;  // near-black borders
    public static final int COLOR_TEXT        = 0x1A1A1A;  // dark text
    public static final int COLOR_TEXT_LIGHT  = 0x5A5A5A;  // secondary text
    public static final int COLOR_TEXT_DIM    = 0x8A8A8A;  // very light text
    public static final int COLOR_SELECT      = 0xB8B4A4;  // highlight/selection color
    public static final int COLOR_WHITE       = 0xFFFFFF;
    public static final int COLOR_BLACK       = 0x000000;

    // Status badge colors
    public static final int COLOR_BLUE        = 0x2196F3;  // Periksa
    public static final int COLOR_YELLOW      = 0xFFC107;  // Menunggu
    public static final int COLOR_GREEN       = 0x4CAF50;  // Selesai
    public static final int COLOR_RED         = 0xF44336;  // Error/Belum

    // Command bar
    public static final int COLOR_CMD_BG      = 0xC8C4B8;  // command bar background
    public static final int COLOR_CMD_BORDER  = 0x3A3A3A;
    public static final int COLOR_CMD_TEXT    = 0x1A1A1A;

    // Title bar
    public static final int COLOR_TITLE_BG    = 0xD0CCC0;
    public static final int COLOR_TITLE_BORDER = 0x2A2A2A;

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
    public static final int PAD          = 12;  // standard padding
    public static final int PAD_SMALL    = 6;
    public static final int PAD_LARGE    = 20;
    public static final int CARD_PAD     = 10;
    public static final int BORDER_WIDTH = 2;
    public static final int CMD_HEIGHT   = 28;  // command bar height
    public static final int TITLE_HEIGHT = 24;  // title bar height
    public static final int CARD_RADIUS  = 0;   // sharp corners (pixel style)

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
        g.setColor(COLOR_TEXT);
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

        // Left command
        if (leftCmd != null && leftCmd.length() > 0) {
            // Draw bordered button
            int lw = FONT_BODY_BOLD.stringWidth(leftCmd) + 16;
            int lx = 4;
            g.setColor(COLOR_CARD_BG);
            g.fillRect(lx, y + 3, lw, CMD_HEIGHT - 6);
            g.setColor(COLOR_CMD_BORDER);
            g.drawRect(lx, y + 3, lw, CMD_HEIGHT - 6);
            g.setColor(COLOR_CMD_TEXT);
            g.drawString(leftCmd, lx + 8, textY, Graphics.TOP | Graphics.LEFT);
        }

        // Right command
        if (rightCmd != null && rightCmd.length() > 0) {
            int rw = FONT_BODY_BOLD.stringWidth(rightCmd) + 16;
            int rx = w - rw - 4;
            g.setColor(COLOR_CARD_BG);
            g.fillRect(rx, y + 3, rw, CMD_HEIGHT - 6);
            g.setColor(COLOR_CMD_BORDER);
            g.drawRect(rx, y + 3, rw, CMD_HEIGHT - 6);
            g.setColor(COLOR_CMD_TEXT);
            g.drawString(rightCmd, rx + 8, textY, Graphics.TOP | Graphics.LEFT);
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
            g.setColor(COLOR_BORDER);
            g.fillRect(x, y, w, h);
            g.setColor(COLOR_CARD_BG);
        } else {
            g.setColor(COLOR_CARD_BG);
            g.fillRect(x, y, w, h);
            g.setColor(COLOR_BORDER);
            g.drawRect(x, y, w, h);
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
        if ("Diperiksa".equals(status) || "Periksa".equals(status)) {
            color = COLOR_BLUE;
        } else if ("Menunggu".equals(status)) {
            color = COLOR_YELLOW;
        } else if ("Selesai".equals(status) || "Siap".equals(status) || "Lunas".equals(status)) {
            color = COLOR_GREEN;
        } else {
            color = COLOR_RED;
        }

        g.setFont(FONT_SMALL_BOLD);
        String label = "Status: " + status;
        int tw = FONT_SMALL_BOLD.stringWidth(label) + 10;
        int th = FONT_SMALL_BOLD.getHeight() + 6;

        g.setColor(color);
        g.fillRect(x, y, tw, th);
        g.setColor(COLOR_BORDER);
        g.drawRect(x, y, tw, th);
        g.setColor(COLOR_WHITE);
        g.drawString(label, x + 5, y + 3, Graphics.TOP | Graphics.LEFT);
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
