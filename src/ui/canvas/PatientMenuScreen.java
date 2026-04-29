package ui.canvas;

import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.game.GameCanvas;
import service.LoginService;

/**
 * Patient Menu — Stitch design menu with numbered items.
 * Options: Daftar Antrian, Cek Antrian, Status Farmasi, Logout.
 */
public class PatientMenuScreen extends BaseScreen {

    private static final String[] MENU_ITEMS = {
        "1. Daftar Antrian",
        "2. Cek Antrian",
        "3. Status Farmasi",
        "4. Logout"
    };

    public PatientMenuScreen() {
        itemCount = MENU_ITEMS.length;
    }

    public String getTitle() { return "Menu Pasien"; }
    public String getLeftCommand() { return "Pilih"; }
    public String getRightCommand() { return "Keluar"; }

    public void paint(Graphics g) {
        this.width = canvas.getWidth();
        this.height = canvas.getHeight();
        
        int y = drawFrame(g);
        setContentClip(g);

        int cx = width / 2;
        int py = y + UITheme.PAD_LARGE - scrollY;

        // ---- Greeting ----
        String user = LoginService.getCurrentUser();
        if (user == null) user = "Pasien";
        g.setFont(UITheme.FONT_BODY);
        g.setColor(UITheme.COLOR_TEXT_LIGHT);
        g.drawString("Selamat Datang,", cx, py, Graphics.TOP | Graphics.HCENTER);
        py += UITheme.FONT_BODY.getHeight() + 2;
        g.setFont(UITheme.FONT_BODY_BOLD);
        g.setColor(UITheme.COLOR_TEXT);
        g.drawString(user, cx, py, Graphics.TOP | Graphics.HCENTER);
        py += UITheme.FONT_BODY_BOLD.getHeight() + UITheme.PAD;

        UITheme.drawDivider(g, UITheme.PAD, py, width - UITheme.PAD * 2);
        py += UITheme.PAD;

        // ---- Menu Items ----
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
        int gameAction = 0;
        try { gameAction = canvas.getGameAction(keyCode); } catch (Exception e) {}

        if (gameAction == GameCanvas.UP || keyCode == -1 || keyCode == '2') {
            selectUp();
        } else if (gameAction == GameCanvas.DOWN || keyCode == -2 || keyCode == '8') {
            selectDown();
        } else if (keyCode >= '1' && keyCode <= '4') {
            selectedIndex = keyCode - '1';
            handleSelection();
        } else if (gameAction == GameCanvas.FIRE || keyCode == -5 || keyCode == -6 || keyCode == '5') {
            handleSelection();
        } else if (keyCode == -7) { // right soft key = Exit
            LoginService.logout();
            canvas.showScreen(new WelcomeScreen());
        }
        canvas.render();
    }

    public void pointerPressed(int x, int y) {
        updateDimensions();
        
        // Soft key areas
        if (isSoftKeyHit(x, y)) {
            if (x < width / 2) handleSelection(); // Left = Pilih
            else {
                LoginService.logout();
                canvas.showScreen(new WelcomeScreen()); // Right = Keluar
            }
            return;
        }

        // Menu items
        int yOff = contentY + UITheme.PAD_LARGE - scrollY;
        // Skip greeting area
        yOff += UITheme.FONT_BODY.getHeight() + 2;
        yOff += UITheme.FONT_BODY_BOLD.getHeight() + UITheme.PAD;
        yOff += UITheme.PAD; // divider

        int itemH = UITheme.FONT_BODY_BOLD.getHeight() + UITheme.PAD * 2;
        int itemW = width - UITheme.PAD * 2;
        
        for (int i = 0; i < MENU_ITEMS.length; i++) {
            int itemY = yOff + i * (itemH + UITheme.PAD_SMALL);
            // Generous vertical hitbox: item height + 10px margin
            if (y >= itemY - 5 && y <= itemY + itemH + 5) {
                selectedIndex = i;
                handleSelection();
                return;
            }
        }
    }

    private void handleSelection() {
        switch (selectedIndex) {
            case 0: // Daftar Antrian
                canvas.showScreen(new PatientSelectScreen(false));
                break;
            case 1: // Cek Antrian
                canvas.showScreen(new PatientSelectScreen(true));
                break;
            case 2: // Status Farmasi
                canvas.showScreen(new PharmacyStatusScreen());
                break;
            case 3: // Logout
                LoginService.logout();
                canvas.showScreen(new WelcomeScreen());
                break;
        }
    }
}
