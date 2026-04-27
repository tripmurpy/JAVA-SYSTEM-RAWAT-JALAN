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
 * Status Farmasi — matches Stitch design #3/#9.
 * Patient views pharmacy/prescription status.
 */
public class PharmacyStatusScreen extends BaseScreen {

    private Vector completedList;
    private PembayaranService pembSvc;

    public PharmacyStatusScreen() {
        completedList = new Vector();
        pembSvc = new PembayaranService();
        loadData();
    }

    private void loadData() {
        AntrianService svc = new AntrianService();
        Vector semua = svc.ambilSemuaAntrian();

        completedList.removeAllElements();
        for (int i = 0; i < semua.size(); i++) {
            Antrian a = (Antrian) semua.elementAt(i);
            if ("Selesai".equals(a.getStatus())) {
                completedList.addElement(a);
            }
        }
    }

    public String getTitle() { return "Status Farmasi"; }
    public String getLeftCommand() { return null; }
    public String getRightCommand() { return "Kembali"; }

    public void paint(Graphics g) {
        int y = drawFrame(g);
        setContentClip(g);

        int cx = width / 2;
        int py = y + UITheme.PAD - scrollY;

        // Header subtitle
        g.setFont(UITheme.FONT_SMALL);
        g.setColor(UITheme.COLOR_TEXT_LIGHT);
        g.drawString("Farmasi / Apotek", cx, py, Graphics.TOP | Graphics.HCENTER);
        py += UITheme.FONT_SMALL.getHeight() + UITheme.PAD;

        if (completedList.size() == 0) {
            // Empty state
            py += UITheme.PAD_LARGE;
            g.setFont(UITheme.FONT_BODY_BOLD);
            g.setColor(UITheme.COLOR_TEXT);
            g.drawString("Belum ada resep", cx, py, Graphics.TOP | Graphics.HCENTER);
            py += UITheme.FONT_BODY_BOLD.getHeight() + UITheme.PAD;
            g.setFont(UITheme.FONT_BODY);
            g.setColor(UITheme.COLOR_TEXT_LIGHT);
            g.drawString("Resep akan tersedia", cx, py, Graphics.TOP | Graphics.HCENTER);
            py += UITheme.FONT_BODY.getHeight() + 2;
            g.drawString("setelah pemeriksaan.", cx, py, Graphics.TOP | Graphics.HCENTER);

            maxScrollY = 0;
            resetClip(g);
            return;
        }

        // Patient pharmacy cards
        int cardX = UITheme.PAD;
        int cardW = width - UITheme.PAD * 2;
        int lineH = UITheme.FONT_BODY.getHeight() + 4;

        for (int i = 0; i < completedList.size(); i++) {
            Antrian a = (Antrian) completedList.elementAt(i);
            String nama = a.getPasien() != null && a.getPasien().getNama() != null
                          ? a.getPasien().getNama() : "Pasien";
            String poli = a.getDokter() != null && a.getDokter().getSpesialisasi() != null
                          ? a.getDokter().getSpesialisasi() : "-";
            int loket = (i % 3) + 1;

            Pembayaran p = pembSvc.ambilByAntrianId(a.getIdAntrian());
            String bayar = (p != null && p.isStatusLunas()) ? "Lunas" : "Belum Bayar";

            int cardH = lineH * 5 + UITheme.PAD;
            UITheme.drawCard(g, cardX, py, cardW, cardH);

            int iy = py + UITheme.CARD_PAD;
            g.setFont(UITheme.FONT_BODY_BOLD);
            g.setColor(UITheme.COLOR_TEXT);
            g.drawString(nama, cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);
            iy += lineH;

            g.setFont(UITheme.FONT_BODY);
            g.drawString("Poli: " + poli, cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);
            iy += lineH;
            g.drawString("Resep: Menunggu", cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);
            iy += lineH;
            g.drawString("Loket: " + loket, cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);
            iy += lineH;

            // Payment badge
            g.drawString("Bayar:", cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);
            int bx = cardX + UITheme.CARD_PAD + UITheme.FONT_BODY.stringWidth("Bayar: ") + 4;
            UITheme.drawStatusBadge(g, bx, iy - 1, bayar);

            py += cardH + UITheme.PAD;
        }

        maxScrollY = Math.max(0, py + scrollY - contentY - contentH);
        resetClip(g);
    }

    public void keyPressed(int keyCode) {
        int gameAction = canvas.getGameAction(keyCode);
        if (gameAction == GameCanvas.UP) scrollUp();
        else if (gameAction == GameCanvas.DOWN) scrollDown();
        else if (keyCode == -7) {
            canvas.showScreen(new PatientMenuScreen());
        }
    }
}
