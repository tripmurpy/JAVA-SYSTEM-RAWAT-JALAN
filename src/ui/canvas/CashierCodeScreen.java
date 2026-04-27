package ui.canvas;

import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.game.GameCanvas;

/**
 * Cashier Payment Code — matches Stitch design #3.
 * Shows large payment code for patient to bring to cashier.
 */
public class CashierCodeScreen extends BaseScreen {

    private String kode;

    public CashierCodeScreen(String kode) {
        this.kode = kode;
    }

    public String getTitle() { return "Pembayaran Kasir"; }
    public String getLeftCommand() { return null; }
    public String getRightCommand() { return "Selesai"; }

    public void paint(Graphics g) {
        int y = drawFrame(g);
        setContentClip(g);

        int cx = width / 2;
        int py = y + UITheme.PAD_LARGE * 2 - scrollY;

        // ---- Icon ----
        g.setColor(UITheme.COLOR_BORDER);
        int iconSize = 30;
        int iconX = cx - iconSize / 2;
        g.drawRect(iconX, py, iconSize, iconSize);
        g.drawLine(iconX + 5, py + iconSize / 2, iconX + iconSize - 5, py + iconSize / 2);
        g.drawLine(iconX + iconSize / 2, py + 5, iconX + iconSize / 2, py + iconSize - 5);
        py += iconSize + UITheme.PAD_LARGE;

        // ---- Title ----
        g.setFont(UITheme.FONT_BODY_BOLD);
        g.setColor(UITheme.COLOR_TEXT);
        g.drawString("Pembayaran Kasir", cx, py, Graphics.TOP | Graphics.HCENTER);
        py += UITheme.FONT_BODY_BOLD.getHeight() + UITheme.PAD;

        g.setFont(UITheme.FONT_BODY);
        g.setColor(UITheme.COLOR_TEXT_LIGHT);
        g.drawString("Tunjukkan kode ini", cx, py, Graphics.TOP | Graphics.HCENTER);
        py += UITheme.FONT_BODY.getHeight() + 2;
        g.drawString("kepada kasir:", cx, py, Graphics.TOP | Graphics.HCENTER);
        py += UITheme.FONT_BODY.getHeight() + UITheme.PAD_LARGE;

        // ---- Big Code ----
        g.setFont(UITheme.FONT_LARGE_BOLD);
        g.setColor(UITheme.COLOR_TEXT);
        g.drawString(kode, cx, py, Graphics.TOP | Graphics.HCENTER);
        g.drawString(kode, cx + 1, py, Graphics.TOP | Graphics.HCENTER);
        py += UITheme.FONT_LARGE_BOLD.getHeight() + UITheme.PAD_LARGE;

        // ---- Divider ----
        UITheme.drawDivider(g, UITheme.PAD, py, width - UITheme.PAD * 2);
        py += UITheme.PAD;

        // ---- Hint ----
        g.setFont(UITheme.FONT_SMALL);
        g.setColor(UITheme.COLOR_TEXT_LIGHT);
        g.drawString("Silakan menuju kasir", cx, py, Graphics.TOP | Graphics.HCENTER);
        py += UITheme.FONT_SMALL.getHeight() + 2;
        g.drawString("untuk pembayaran tunai/EDC.", cx, py, Graphics.TOP | Graphics.HCENTER);

        maxScrollY = 0; // Single page, no scroll needed
        resetClip(g);
    }

    public void keyPressed(int keyCode) {
        if (keyCode == -7 || canvas.getGameAction(keyCode) == GameCanvas.FIRE) {
            canvas.showScreen(new PatientMenuScreen());
        }
    }
}
