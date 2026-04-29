package ui.canvas;

import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.game.GameCanvas;
import ui.ScreenManager;

/**
 * Welcome / Splash screen — exactly matching the J2ME Legacy image.
 */
public class WelcomeScreen extends BaseScreen {

    // 0: click here (Pasien), 1: ADMIN (Admin)
    private static final int BTN_CLICK_HERE = 0;
    private static final int BTN_ADMIN = 1;

    public WelcomeScreen() {
        itemCount = 2;
        selectedIndex = BTN_CLICK_HERE; // Default focus on click here
    }

    public String getTitle() { return null; } // No standard title bar
    public String getLeftCommand() { return null; } // No standard left soft key
    public String getRightCommand() { return null; } // No standard right soft key

    public void paint(Graphics g) {
        // Update dimensions in case they changed
        this.width = canvas.getWidth();
        this.height = canvas.getHeight();
        
        // Draw background only
        int y = drawFrame(g);
        setContentClip(g);

        // ---- HEADER ----
        int py = UITheme.PAD_LARGE;
        
        // Logo (Cross with S style)
        int logoX = UITheme.PAD_LARGE;
        g.setColor(UITheme.COLOR_BORDER);
        // Draw cross bracket style [ S ]
        g.drawLine(logoX, py, logoX + 4, py);
        g.drawLine(logoX, py, logoX, py + 16);
        g.drawLine(logoX, py + 16, logoX + 4, py + 16);
        
        g.drawLine(logoX + 16, py, logoX + 12, py);
        g.drawLine(logoX + 16, py, logoX + 16, py + 16);
        g.drawLine(logoX + 16, py + 16, logoX + 12, py + 16);
        
        // Draw 'S' in middle
        g.setFont(UITheme.FONT_SMALL_BOLD);
        g.drawString("S", logoX + 8, py, Graphics.TOP | Graphics.HCENTER);

        // Header Text
        g.setFont(UITheme.FONT_SMALL);
        g.setColor(UITheme.COLOR_TEXT);
        int textX = logoX + 22;
        g.drawString("Klinik", textX, py - 2, Graphics.TOP | Graphics.LEFT);
        g.drawString("Sehat", textX, py + 6, Graphics.TOP | Graphics.LEFT);
        g.drawString("Sejahtera", textX, py + 14, Graphics.TOP | Graphics.LEFT);

        // ADMIN button (Top Right)
        int adminW = 40;
        int adminH = UITheme.FONT_SMALL.getHeight() + 4;
        int adminX = width - UITheme.PAD_LARGE - adminW;
        
        if (selectedIndex == BTN_ADMIN) {
            g.setColor(UITheme.COLOR_SELECT);
            g.fillRect(adminX, py, adminW, adminH);
            g.setColor(UITheme.COLOR_WHITE);
        } else {
            g.setColor(UITheme.COLOR_BG);
            g.fillRect(adminX, py, adminW, adminH);
            g.setColor(UITheme.COLOR_BORDER);
            g.drawRect(adminX, py, adminW, adminH);
            g.setColor(UITheme.COLOR_TEXT);
        }
        g.drawString("ADMIN", adminX + adminW / 2, py + 2, Graphics.TOP | Graphics.HCENTER);

        // ---- MAIN CENTER TEXT ----
        int cx = width / 2;
        py = height / 2 - 40; // Center vertically
        
        g.setFont(UITheme.FONT_LARGE_BOLD);
        g.setColor(UITheme.COLOR_TEXT);
        g.drawString("KLINIK", cx, py, Graphics.TOP | Graphics.HCENTER);
        py += UITheme.FONT_LARGE_BOLD.getHeight();
        g.drawString("SEHAT", cx, py, Graphics.TOP | Graphics.HCENTER);
        py += UITheme.FONT_LARGE_BOLD.getHeight();
        g.drawString("SEJAHTERA", cx, py, Graphics.TOP | Graphics.HCENTER);
        py += UITheme.FONT_LARGE_BOLD.getHeight() + 4;
        
        g.setFont(UITheme.FONT_BODY);
        g.drawString("Sistem Rawat Jalan", cx, py, Graphics.TOP | Graphics.HCENTER);

        // ---- BOTTOM BUTTON ----
        int btnW = 80;
        int btnH = UITheme.FONT_BODY_BOLD.getHeight() + UITheme.PAD_LARGE;
        int btnX = cx - btnW / 2;
        int btnY = height - UITheme.PAD_LARGE * 2 - btnH;
        
        if (selectedIndex == BTN_CLICK_HERE) {
            g.setColor(UITheme.COLOR_SELECT);
            g.fillRect(btnX, btnY, btnW, btnH);
            g.setColor(UITheme.COLOR_WHITE);
        } else {
            g.setColor(UITheme.COLOR_BG);
            g.fillRect(btnX, btnY, btnW, btnH);
            g.setColor(UITheme.COLOR_BORDER);
            g.drawRect(btnX, btnY, btnW, btnH);
            g.setColor(UITheme.COLOR_TEXT);
        }
        g.setFont(UITheme.FONT_BODY_BOLD);
        g.drawString("click here", cx, btnY + (btnH - UITheme.FONT_BODY_BOLD.getHeight()) / 2, Graphics.TOP | Graphics.HCENTER);

        maxScrollY = 0; // No scrolling needed for this splash screen
        resetClip(g);
    }

    public void keyPressed(int keyCode) {
        int gameAction = 0;
        try {
            gameAction = canvas.getGameAction(keyCode);
        } catch (Exception e) {}

        if (gameAction == GameCanvas.UP || keyCode == -1 || keyCode == '2') {
            selectedIndex = BTN_ADMIN;
        } else if (gameAction == GameCanvas.DOWN || keyCode == -2 || keyCode == '8') {
            selectedIndex = BTN_CLICK_HERE;
        } else if (gameAction == GameCanvas.FIRE
                   || keyCode == -5  // center/select
                   || keyCode == 10  // Enter
                   || keyCode == 13
                   || keyCode == '5') { // 5 key as fire
            handleSelection();
        }
        canvas.render();
    }

    public void pointerPressed(int x, int y) {
        updateDimensions();
        int w = this.width;
        int h = this.height;
        
        // ADMIN button hitbox (top right corner area)
        // Using a very generous 80x80 corner
        if (x >= w - 80 && y <= 80) {
            selectedIndex = BTN_ADMIN;
            handleSelection();
            return;
        }

        // Center / Main Button hitbox (bottom area)
        // The button is drawn around h - 80. We'll accept clicks in a large bottom-center block.
        int btnW = 160; // Wider hitbox
        int btnH = 100; // Taller hitbox
        int btnX = w / 2 - btnW / 2;
        int btnY = h - 120; // Starts 120px from bottom

        if (x >= btnX && x <= btnX + btnW && y >= btnY) {
            selectedIndex = BTN_CLICK_HERE;
            handleSelection();
            return;
        }
    }

    private void handleSelection() {
        if (selectedIndex == BTN_CLICK_HERE) {
            canvas.showScreen(new LoginScreen(false)); // Pasien
        } else if (selectedIndex == BTN_ADMIN) {
            canvas.showScreen(new LoginScreen(true)); // Admin
        }
    }
}
