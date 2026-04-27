package ui.canvas;

import java.util.Vector;
import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.game.GameCanvas;
import model.Antrian;
import model.Pembayaran;
import service.AntrianService;
import service.PembayaranService;

/**
 * Payment List for Admin — matches Stitch design #8.
 * Shows all patients with payment status for management.
 */
public class PaymentListScreen extends BaseScreen {

    private Vector antrianList;
    private PembayaranService pembSvc;

    public PaymentListScreen() {
        pembSvc = new PembayaranService();
        loadData();
    }

    private void loadData() {
        AntrianService svc = new AntrianService();
        antrianList = svc.ambilSemuaAntrian();
        itemCount = antrianList.size();
    }

    public String getTitle() { return "Kelola Pembayaran"; }
    public String getLeftCommand() { return "Kelola"; }
    public String getRightCommand() { return "Kembali"; }

    public void paint(Graphics g) {
        int y = drawFrame(g);
        setContentClip(g);

        int cx = width / 2;
        int py = y + UITheme.PAD - scrollY;

        if (antrianList.size() == 0) {
            py += UITheme.PAD_LARGE;
            g.setFont(UITheme.FONT_BODY);
            g.setColor(UITheme.COLOR_TEXT_LIGHT);
            g.drawString("Belum ada data.", cx, py, Graphics.TOP | Graphics.HCENTER);
            maxScrollY = 0;
            resetClip(g);
            return;
        }

        // Patient payment cards
        int cardX = UITheme.PAD;
        int cardW = width - UITheme.PAD * 2;
        int lineH = UITheme.FONT_BODY.getHeight() + 4;

        for (int i = 0; i < antrianList.size(); i++) {
            Antrian a = (Antrian) antrianList.elementAt(i);
            String nama = a.getPasien() != null && a.getPasien().getNama() != null
                          ? a.getPasien().getNama() : "Pasien";
            String noUrut = formatNoUrut(a.getNoUrut());

            Pembayaran p = pembSvc.ambilByAntrianId(a.getIdAntrian());
            String bayar = "Belum Bayar";
            String biaya = "-";
            if (p != null) {
                bayar = p.isStatusLunas() ? "Lunas" : "Belum Bayar";
                biaya = PembayaranService.formatRupiah(p.getTotalBiaya());
            }

            boolean selected = (i == selectedIndex);
            int cardH = lineH * 3 + UITheme.PAD;

            if (selected) {
                g.setColor(UITheme.COLOR_SELECT);
                g.fillRect(cardX, py, cardW, cardH);
            }
            UITheme.drawCard(g, cardX, py, cardW, cardH);

            int iy = py + UITheme.CARD_PAD;
            g.setFont(UITheme.FONT_BODY_BOLD);
            g.setColor(UITheme.COLOR_TEXT);
            g.drawString(nama, cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);
            iy += lineH;

            g.setFont(UITheme.FONT_BODY);
            g.drawString(noUrut + " | " + biaya, cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);
            iy += lineH;

            UITheme.drawStatusBadge(g, cardX + UITheme.CARD_PAD, iy, bayar);

            py += cardH + UITheme.PAD_SMALL;
        }

        maxScrollY = Math.max(0, py + scrollY - contentY - contentH);
        resetClip(g);
    }

    public void keyPressed(int keyCode) {
        int gameAction = canvas.getGameAction(keyCode);

        if (gameAction == GameCanvas.UP) selectUp();
        else if (gameAction == GameCanvas.DOWN) selectDown();
        else if (gameAction == GameCanvas.FIRE || keyCode == -5 || keyCode == -6) {
            if (selectedIndex >= 0 && selectedIndex < antrianList.size()) {
                Antrian a = (Antrian) antrianList.elementAt(selectedIndex);
                Pembayaran p = pembSvc.ambilByAntrianId(a.getIdAntrian());
                if (p != null) {
                    canvas.showScreen(new ManagePaymentScreen(p, a));
                }
            }
        } else if (keyCode == -7) {
            canvas.showScreen(new AdminDashScreen());
        }
    }

    private String formatNoUrut(int no) {
        String num;
        if (no < 10) num = "00" + no;
        else if (no < 100) num = "0" + no;
        else num = String.valueOf(no);
        return "#" + num;
    }
}
