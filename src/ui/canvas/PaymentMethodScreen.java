package ui.canvas;

import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Alert;
import javax.microedition.lcdui.AlertType;
import javax.microedition.lcdui.game.GameCanvas;
import model.Antrian;
import model.Pembayaran;
import service.PembayaranService;
import ui.ScreenManager;

/**
 * Payment Method Selection — matches Stitch design #1.
 * Transfer Bank or Bayar di Kasir.
 */
public class PaymentMethodScreen extends BaseScreen {

    private Antrian antrian;
    private Pembayaran pembayaran;
    private static final String[] METHODS = {
        "1. Transfer Bank",
        "2. Bayar di Kasir"
    };

    public PaymentMethodScreen(Antrian antrian) {
        this.antrian = antrian;
        PembayaranService svc = new PembayaranService();
        this.pembayaran = svc.ambilByAntrianId(antrian.getIdAntrian());
        itemCount = METHODS.length;
    }

    public String getTitle() { return "Metode Pembayaran"; }
    public String getLeftCommand() { return "Pilih"; }
    public String getRightCommand() { return "Kembali"; }

    public void paint(Graphics g) {
        int y = drawFrame(g);
        setContentClip(g);

        int cx = width / 2;
        int py = y + UITheme.PAD - scrollY;

        // ---- Total Card ----
        double biaya = pembayaran != null ? pembayaran.getTotalBiaya() : 150000;
        int cardX = UITheme.PAD;
        int cardW = width - UITheme.PAD * 2;
        int cardH = UITheme.FONT_BODY.getHeight() * 2 + UITheme.PAD * 2;

        UITheme.drawCard(g, cardX, py, cardW, cardH);
        int iy = py + UITheme.CARD_PAD;
        g.setFont(UITheme.FONT_BODY);
        g.setColor(UITheme.COLOR_TEXT);
        g.drawString("Total Tagihan:", cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);
        iy += UITheme.FONT_BODY.getHeight() + 4;
        g.setFont(UITheme.FONT_BODY_BOLD);
        g.drawString(PembayaranService.formatRupiah(biaya),
            cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);

        py += cardH + UITheme.PAD;

        UITheme.drawDivider(g, UITheme.PAD, py, width - UITheme.PAD * 2);
        py += UITheme.PAD;

        // ---- Method Items ----
        int itemW = width - UITheme.PAD * 2;
        int itemH = UITheme.FONT_BODY_BOLD.getHeight() + UITheme.PAD * 2;

        for (int i = 0; i < METHODS.length; i++) {
            UITheme.drawSelectableItem(g,
                UITheme.PAD, py, itemW, itemH,
                METHODS[i], i == selectedIndex);
            py += itemH + UITheme.PAD_SMALL;

            // Sub-label
            g.setFont(UITheme.FONT_SMALL);
            g.setColor(UITheme.COLOR_TEXT_LIGHT);
            String sub = i == 0 ? "   BCA / BNI / BRI" : "   Tunai / EDC";
            g.drawString(sub, UITheme.PAD + 4, py - 4, Graphics.TOP | Graphics.LEFT);
            py += UITheme.FONT_SMALL.getHeight() + 2;
        }

        maxScrollY = Math.max(0, py + scrollY - contentY - contentH);
        resetClip(g);
    }

    public void keyPressed(int keyCode) {
        int gameAction = canvas.getGameAction(keyCode);

        if (gameAction == GameCanvas.UP) selectUp();
        else if (gameAction == GameCanvas.DOWN) selectDown();
        else if (gameAction == GameCanvas.FIRE || keyCode == -5 || keyCode == -6) {
            if (pembayaran == null) return;
            if (selectedIndex == 0) {
                // Transfer Bank
                canvas.showScreen(new BankTransferScreen(pembayaran, antrian));
            } else {
                // Bayar di Kasir
                PembayaranService svc = new PembayaranService();
                svc.bayar(pembayaran.getIdPembayaran(), "Kasir");

                String kode = pembayaran.getIdPembayaran();
                if (kode.length() > 6) kode = kode.substring(kode.length() - 6);

                canvas.showScreen(new CashierCodeScreen(kode));
            }
        } else if (keyCode == -7) {
            canvas.showScreen(new PatientMenuScreen());
        }
    }
}
