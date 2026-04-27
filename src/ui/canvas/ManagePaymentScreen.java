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
 * Manage Pembayaran — matches Stitch design #8.
 * Admin sets payment status.
 */
public class ManagePaymentScreen extends BaseScreen {

    private Pembayaran pembayaran;
    private Antrian antrian;
    private static final String[] OPTIONS = {
        "1. Belum Bayar",
        "2. Lunas",
        "3. Menunggu Verifikasi"
    };

    public ManagePaymentScreen(Pembayaran pembayaran, Antrian antrian) {
        this.pembayaran = pembayaran;
        this.antrian = antrian;
        itemCount = OPTIONS.length;
    }

    public String getTitle() { return "Kelola Pembayaran"; }
    public String getLeftCommand() { return "Simpan"; }
    public String getRightCommand() { return "Kembali"; }

    public void paint(Graphics g) {
        int y = drawFrame(g);
        setContentClip(g);

        int cx = width / 2;
        int py = y + UITheme.PAD - scrollY;

        // ---- Patient Name ----
        String nama = antrian.getPasien() != null && antrian.getPasien().getNama() != null
                      ? antrian.getPasien().getNama() : "-";
        String noUrut = formatNoUrut(antrian.getNoUrut());

        int cardX = UITheme.PAD;
        int cardW = width - UITheme.PAD * 2;
        int lineH = UITheme.FONT_BODY.getHeight() + 4;

        int infoH = lineH * 2 + UITheme.PAD;
        UITheme.drawCard(g, cardX, py, cardW, infoH);
        int iy = py + UITheme.CARD_PAD;
        g.setFont(UITheme.FONT_BODY_BOLD);
        g.setColor(UITheme.COLOR_TEXT);
        g.drawString(nama, cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);
        iy += lineH;
        g.setFont(UITheme.FONT_BODY);
        g.drawString("Antrian: " + noUrut, cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);
        py += infoH + UITheme.PAD;

        // ---- Total ----
        int totalH = lineH * 2 + UITheme.PAD;
        UITheme.drawCard(g, cardX, py, cardW, totalH);
        iy = py + UITheme.CARD_PAD;
        g.setFont(UITheme.FONT_BODY);
        g.setColor(UITheme.COLOR_TEXT);
        g.drawString("Total Tagihan:", cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);
        iy += lineH;
        g.setFont(UITheme.FONT_BODY_BOLD);
        g.drawString(PembayaranService.formatRupiah(pembayaran.getTotalBiaya()),
            cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);
        py += totalH + UITheme.PAD;

        // ---- Current Status ----
        String currentStatus = pembayaran.isStatusLunas() ? "Lunas" : "Belum Bayar";
        g.setFont(UITheme.FONT_BODY);
        g.setColor(UITheme.COLOR_TEXT);
        g.drawString("Status saat ini:", cardX, py, Graphics.TOP | Graphics.LEFT);
        int bx = cardX + UITheme.FONT_BODY.stringWidth("Status saat ini: ") + 4;
        UITheme.drawStatusBadge(g, bx, py - 1, currentStatus);
        py += UITheme.FONT_BODY.getHeight() + UITheme.PAD;

        UITheme.drawDivider(g, UITheme.PAD, py, cardW);
        py += UITheme.PAD;

        // ---- Option Items ----
        g.setFont(UITheme.FONT_SMALL_BOLD);
        g.setColor(UITheme.COLOR_TEXT);
        g.drawString("UBAH STATUS:", UITheme.PAD, py, Graphics.TOP | Graphics.LEFT);
        py += UITheme.FONT_SMALL_BOLD.getHeight() + UITheme.PAD_SMALL;

        int itemW = width - UITheme.PAD * 2;
        int itemH = UITheme.FONT_BODY_BOLD.getHeight() + UITheme.PAD * 2;

        for (int i = 0; i < OPTIONS.length; i++) {
            UITheme.drawSelectableItem(g,
                UITheme.PAD, py, itemW, itemH,
                OPTIONS[i], i == selectedIndex);
            py += itemH + UITheme.PAD_SMALL;
        }

        maxScrollY = Math.max(0, py + scrollY - contentY - contentH);
        resetClip(g);
    }

    public void keyPressed(int keyCode) {
        int gameAction = canvas.getGameAction(keyCode);

        if (gameAction == GameCanvas.UP) selectUp();
        else if (gameAction == GameCanvas.DOWN) selectDown();
        else if (gameAction == GameCanvas.FIRE || keyCode == -5 || keyCode == -6) {
            saveStatus();
        } else if (keyCode == -7) {
            canvas.showScreen(new PatientDetailScreen(antrian));
        }
    }

    private void saveStatus() {
        PembayaranService svc = new PembayaranService();
        boolean lunas = (selectedIndex == 1);
        svc.ubahStatus(pembayaran.getIdPembayaran(), lunas);

        String msg = lunas ? "Lunas" : "Belum Bayar";
        if (selectedIndex == 2) msg = "Menunggu Verifikasi";

        Alert alert = new Alert("Tersimpan",
            "Status: [" + msg + "]", null, AlertType.INFO);
        alert.setTimeout(2000);
        ScreenManager.showAlert(alert, canvas);
        canvas.showScreen(new QueueListScreen());
    }

    private String formatNoUrut(int no) {
        String num;
        if (no < 10) num = "00" + no;
        else if (no < 100) num = "0" + no;
        else num = String.valueOf(no);
        return "#" + num;
    }
}
