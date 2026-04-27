package ui.canvas;

import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.game.GameCanvas;
import ui.ScreenManager;

/**
 * Welcome / Splash screen — matches Stitch Welcome design.
 * Shows clinic logo, name, and role selection buttons.
 */
public class WelcomeScreen extends BaseScreen {

    private static final String[] MENU_ITEMS = {
        "1. Pasien",
        "2. Admin / Dokter"
    };

    public WelcomeScreen() {
        itemCount = MENU_ITEMS.length;
    }

    public String getTitle() { return "Klinik Sehat Sejahtera"; }
    public String getLeftCommand() { return null; }
    public String getRightCommand() { return "Keluar"; }

    public void paint(Graphics g) {
        int y = drawFrame(g);
        setContentClip(g);

        int cx = width / 2;
        int py = y + UITheme.PAD_LARGE - scrollY;

        // ---- Clinic Logo (pixel art style) ----
        g.setFont(UITheme.FONT_LARGE_BOLD);
        g.setColor(UITheme.COLOR_TEXT);

        // Draw a simple cross/medical icon
        int iconSize = 40;
        int iconX = cx - iconSize / 2;
        int iconY = py;
        g.setColor(UITheme.COLOR_BORDER);
        // Vertical bar of cross
        g.fillRect(iconX + 15, iconY, 10, iconSize);
        // Horizontal bar of cross
        g.fillRect(iconX, iconY + 15, iconSize, 10);
        // Circle around it
        g.drawRect(iconX - 4, iconY - 4, iconSize + 8, iconSize + 8);

        py += iconSize + UITheme.PAD;

        // ---- Clinic Name ----
        g.setFont(UITheme.FONT_BODY_BOLD);
        g.setColor(UITheme.COLOR_TEXT);
        g.drawString("Klinik Sehat", cx, py, Graphics.TOP | Graphics.HCENTER);
        py += UITheme.FONT_BODY_BOLD.getHeight() + 2;
        g.drawString("Sejahtera", cx, py, Graphics.TOP | Graphics.HCENTER);
        py += UITheme.FONT_BODY_BOLD.getHeight() + UITheme.PAD_LARGE;

        // ---- Divider ----
        UITheme.drawDivider(g, UITheme.PAD, py, width - UITheme.PAD * 2);
        py += UITheme.PAD;

        // ---- Subtitle ----
        g.setFont(UITheme.FONT_SMALL);
        g.setColor(UITheme.COLOR_TEXT_LIGHT);
        g.drawString("Masuk Sebagai:", cx, py, Graphics.TOP | Graphics.HCENTER);
        py += UITheme.FONT_SMALL.getHeight() + UITheme.PAD;

        // ---- Role Selection Items ----
        int itemW = width - UITheme.PAD * 2;
        int itemH = UITheme.FONT_BODY_BOLD.getHeight() + UITheme.PAD * 2;

        for (int i = 0; i < MENU_ITEMS.length; i++) {
            UITheme.drawSelectableItem(g,
                UITheme.PAD, py, itemW, itemH,
                MENU_ITEMS[i], i == selectedIndex);
            py += itemH + UITheme.PAD_SMALL;
        }

        maxScrollY = Math.max(0, py + scrollY - contentY - contentH);
        resetClip(g);
    }

    public void keyPressed(int keyCode) {
        int gameAction = canvas.getGameAction(keyCode);

        if (gameAction == GameCanvas.UP) {
            selectUp();
        } else if (gameAction == GameCanvas.DOWN) {
            selectDown();
        } else if (gameAction == GameCanvas.FIRE
                   || keyCode == -5  // center/select
                   || keyCode == -6  // left soft key
                   || keyCode == 10  // Enter
                   || keyCode == 13) { // CR
            handleSelection();
        } else if (keyCode == -7) { // right soft key → Exit
            canvas.stop();
            ScreenManager.getMidlet().notifyDestroyed();
        }
    }

    public void pointerPressed(int x, int y) {
        int py = UITheme.TITLE_HEIGHT + UITheme.PAD_LARGE - scrollY;
        py += 40 + UITheme.PAD; // icon
        py += UITheme.FONT_BODY_BOLD.getHeight() * 2 + 2 + UITheme.PAD_LARGE; // name
        py += 1 + UITheme.PAD; // divider
        py += UITheme.FONT_SMALL.getHeight() + UITheme.PAD; // subtitle

        int itemW = width - UITheme.PAD * 2;
        int itemH = UITheme.FONT_BODY_BOLD.getHeight() + UITheme.PAD * 2;

        for (int i = 0; i < MENU_ITEMS.length; i++) {
            if (x >= UITheme.PAD && x <= UITheme.PAD + itemW &&
                y >= py && y <= py + itemH) {
                selectedIndex = i;
                handleSelection();
                return;
            }
            py += itemH + UITheme.PAD_SMALL;
        }

        // Check soft keys
        if (y >= height - UITheme.CMD_HEIGHT) {
            if (x < width / 2) {
                // Left side
            } else {
                // Right side ("Keluar")
                canvas.stop();
                ScreenManager.getMidlet().notifyDestroyed();
            }
        }
    }

    private void handleSelection() {
        if (selectedIndex == 0) {
            canvas.showScreen(new LoginScreen(false));
        } else {
            canvas.showScreen(new LoginScreen(true));
        }
    }
}
