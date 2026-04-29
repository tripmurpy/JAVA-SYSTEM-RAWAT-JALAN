package ui.canvas;

import java.util.Vector;
import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.game.GameCanvas;
import service.LoginService;
import service.AntrianService;

/**
 * Admin Dashboard — Stitch style.
 * Shows queue statistics and admin menu options.
 */
public class AdminDashScreen extends BaseScreen {

    private static final String[] MENU_ITEMS = {
        "1. Monitor Pasien",
        "2. Kelola Pembayaran",
        "3. Antrean Resep",
        "4. Logout"
    };

    private int totalAntrian;
    private int menunggu;
    private int diperiksa;
    private int selesai;

    public AdminDashScreen() {
        itemCount = MENU_ITEMS.length;
        loadStats();
    }

    private void loadStats() {
        AntrianService svc = new AntrianService();
        Vector semua = svc.ambilSemuaAntrian();
        totalAntrian = semua.size();
        menunggu = 0;
        diperiksa = 0;
        selesai = 0;
        for (int i = 0; i < semua.size(); i++) {
            model.Antrian a = (model.Antrian) semua.elementAt(i);
            String s = a.getStatus();
            if ("Menunggu".equals(s)) menunggu++;
            else if ("Diperiksa".equals(s)) diperiksa++;
            else if ("Selesai".equals(s)) selesai++;
        }
    }

    public String getTitle() { return "Dashboard Admin"; }
    public String getLeftCommand() { return "Pilih"; }
    public String getRightCommand() { return "Logout"; }

    public void paint(Graphics g) {
        this.width = canvas.getWidth();
        this.height = canvas.getHeight();
        
        int y = drawFrame(g);
        setContentClip(g);

        int cx = width / 2;
        int py = y + UITheme.PAD - scrollY;

        // ---- Stats Card ----
        int cardX = UITheme.PAD;
        int cardW = width - UITheme.PAD * 2;
        int cardH = UITheme.FONT_BODY_BOLD.getHeight() * 5 + UITheme.PAD * 3;
        UITheme.drawCard(g, cardX, py, cardW, cardH);

        int iy = py + UITheme.CARD_PAD;
        g.setFont(UITheme.FONT_BODY_BOLD);
        g.setColor(UITheme.COLOR_TEXT);
        g.drawString("Statistik Hari Ini", cx, iy, Graphics.TOP | Graphics.HCENTER);
        iy += UITheme.FONT_BODY_BOLD.getHeight() + UITheme.PAD_SMALL;

        UITheme.drawDivider(g, cardX + 6, iy, cardW - 12);
        iy += UITheme.PAD_SMALL;

        g.setFont(UITheme.FONT_BODY);
        g.setColor(UITheme.COLOR_TEXT);
        g.drawString("Total   : " + totalAntrian, cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);
        iy += UITheme.FONT_BODY.getHeight() + 2;
        g.drawString("Menunggu : " + menunggu, cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);
        iy += UITheme.FONT_BODY.getHeight() + 2;
        g.drawString("Periksa  : " + diperiksa, cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);
        iy += UITheme.FONT_BODY.getHeight() + 2;
        g.drawString("Selesai  : " + selesai, cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);

        py += cardH + UITheme.PAD;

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
        } else if (keyCode == -7) { // right soft key = Logout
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
                canvas.showScreen(new WelcomeScreen()); // Right = Logout
            }
            return;
        }

        // Stats card skip area
        int yOff = contentY + UITheme.PAD - scrollY;
        int cardH = UITheme.FONT_BODY_BOLD.getHeight() * 5 + UITheme.PAD * 3;
        yOff += cardH + UITheme.PAD;
        yOff += UITheme.PAD; // divider

        int itemH = UITheme.FONT_BODY_BOLD.getHeight() + UITheme.PAD * 2;
        for (int i = 0; i < MENU_ITEMS.length; i++) {
            int itemY = yOff + i * (itemH + UITheme.PAD_SMALL);
            // Generous vertical hitbox
            if (y >= itemY - 5 && y <= itemY + itemH + 5) {
                selectedIndex = i;
                handleSelection();
                return;
            }
        }
    }

    private void handleSelection() {
        switch (selectedIndex) {
            case 0: // Monitor Pasien
                canvas.showScreen(new QueueListScreen());
                break;
            case 1: // Kelola Pembayaran
                canvas.showScreen(new PaymentListScreen());
                break;
            case 2: // Antrean Resep
                canvas.showScreen(new PrescriptionQueueScreen());
                break;
            case 3: // Logout
                LoginService.logout();
                canvas.showScreen(new WelcomeScreen());
                break;
        }
    }
}
