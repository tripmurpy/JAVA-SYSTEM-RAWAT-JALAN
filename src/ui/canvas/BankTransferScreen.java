package ui.canvas;

import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Alert;
import javax.microedition.lcdui.AlertType;
import javax.microedition.lcdui.game.GameCanvas;
import model.Pembayaran;
import model.Antrian;
import service.PembayaranService;
import ui.ScreenManager;

/**
 * Bank Transfer Details — matches Stitch design #2.
 * Shows bank account cards for BCA and BNI.
 */
public class BankTransferScreen extends BaseScreen {

    private Pembayaran pembayaran;
    private Antrian antrian;

    public BankTransferScreen(Pembayaran pembayaran, Antrian antrian) {
        this.pembayaran = pembayaran;
        this.antrian = antrian;
    }

    public String getTitle() { return "Transfer Bank"; }
    public String getLeftCommand() { return "Konfirmasi"; }
    public String getRightCommand() { return "Kembali"; }

    public void paint(Graphics g) {
        int y = drawFrame(g);
        setContentClip(g);

        int cx = width / 2;
        int py = y + UITheme.PAD - scrollY;

        // ---- Total ----
        int cardX = UITheme.PAD;
        int cardW = width - UITheme.PAD * 2;
        int lineH = UITheme.FONT_BODY.getHeight() + 4;

        int amountH = lineH * 2 + UITheme.PAD;
        UITheme.drawCard(g, cardX, py, cardW, amountH);
        int iy = py + UITheme.CARD_PAD;
        g.setFont(UITheme.FONT_BODY);
        g.setColor(UITheme.COLOR_TEXT);
        g.drawString("Total Pembayaran:", cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);
        iy += lineH;
        g.setFont(UITheme.FONT_BODY_BOLD);
        g.drawString(PembayaranService.formatRupiah(pembayaran.getTotalBiaya()),
            cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);
        py += amountH + UITheme.PAD;

        // ---- Bank BCA Card ----
        int bankCardH = lineH * 4 + UITheme.PAD;
        UITheme.drawCard(g, cardX, py, cardW, bankCardH);
        iy = py + UITheme.CARD_PAD;
        g.setFont(UITheme.FONT_BODY_BOLD);
        g.setColor(UITheme.COLOR_TEXT);
        g.drawString("Bank BCA", cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);
        iy += lineH;

        g.setFont(UITheme.FONT_BODY);
        g.drawString("No. Rek:", cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);
        iy += lineH;
        g.setFont(UITheme.FONT_BODY_BOLD);
        g.drawString("012-345-6789", cardX + UITheme.CARD_PAD + 4, iy, Graphics.TOP | Graphics.LEFT);
        iy += lineH;
        g.setFont(UITheme.FONT_BODY);
        g.setColor(UITheme.COLOR_TEXT_LIGHT);
        g.drawString("a.n. Klinik Sehat Sejahtera", cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);
        py += bankCardH + UITheme.PAD;

        // ---- Bank BNI Card ----
        UITheme.drawCard(g, cardX, py, cardW, bankCardH);
        iy = py + UITheme.CARD_PAD;
        g.setFont(UITheme.FONT_BODY_BOLD);
        g.setColor(UITheme.COLOR_TEXT);
        g.drawString("Bank BNI", cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);
        iy += lineH;

        g.setFont(UITheme.FONT_BODY);
        g.drawString("No. Rek:", cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);
        iy += lineH;
        g.setFont(UITheme.FONT_BODY_BOLD);
        g.drawString("098-765-4321", cardX + UITheme.CARD_PAD + 4, iy, Graphics.TOP | Graphics.LEFT);
        iy += lineH;
        g.setFont(UITheme.FONT_BODY);
        g.setColor(UITheme.COLOR_TEXT_LIGHT);
        g.drawString("a.n. Klinik Sehat Sejahtera", cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);
        py += bankCardH + UITheme.PAD;

        // ---- Instruction ----
        g.setFont(UITheme.FONT_SMALL);
        g.setColor(UITheme.COLOR_TEXT_LIGHT);
        g.drawString("Tekan 'Konfirmasi'", cx, py, Graphics.TOP | Graphics.HCENTER);
        py += UITheme.FONT_SMALL.getHeight() + 2;
        g.drawString("setelah transfer.", cx, py, Graphics.TOP | Graphics.HCENTER);

        maxScrollY = Math.max(0, py + UITheme.PAD_LARGE + scrollY - contentY - contentH);
        resetClip(g);
    }

    public void keyPressed(int keyCode) {
        int gameAction = canvas.getGameAction(keyCode);

        if (gameAction == GameCanvas.UP) scrollUp();
        else if (gameAction == GameCanvas.DOWN) scrollDown();
        else if (keyCode == -6 || gameAction == GameCanvas.FIRE) {
            // Confirm transfer
            PembayaranService svc = new PembayaranService();
            svc.bayar(pembayaran.getIdPembayaran(), "Transfer Bank");

            Alert alert = new Alert("Berhasil",
                "Transfer berhasil\ndikonfirmasi.\n\nTerima kasih!",
                null, AlertType.INFO);
            alert.setTimeout(3000);
            ScreenManager.showAlert(alert, canvas);
            // After alert, go back to patient menu
            canvas.showScreen(new PatientMenuScreen());
        } else if (keyCode == -7) {
            canvas.showScreen(new PaymentMethodScreen(antrian));
        }
    }
}
