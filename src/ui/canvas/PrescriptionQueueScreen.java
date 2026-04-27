package ui.canvas;

import java.util.Vector;
import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.game.GameCanvas;
import model.Antrian;
import service.AntrianService;

/**
 * Antrean Resep (Pharmacist Queue) — matches Stitch designs #9/#14.
 * Pharmacist/admin view of prescription queue.
 */
public class PrescriptionQueueScreen extends BaseScreen {

    private Vector selesaiList;

    public PrescriptionQueueScreen() {
        selesaiList = new Vector();
        loadData();
    }

    private void loadData() {
        AntrianService svc = new AntrianService();
        Vector semua = svc.ambilSemuaAntrian();

        selesaiList.removeAllElements();
        for (int i = 0; i < semua.size(); i++) {
            Antrian a = (Antrian) semua.elementAt(i);
            if ("Selesai".equals(a.getStatus()) || "Diperiksa".equals(a.getStatus())) {
                selesaiList.addElement(a);
            }
        }
        itemCount = selesaiList.size();
    }

    public String getTitle() { return "Antrean Resep"; }
    public String getLeftCommand() { return null; }
    public String getRightCommand() { return "Kembali"; }

    public void paint(Graphics g) {
        int y = drawFrame(g);
        setContentClip(g);

        int cx = width / 2;
        int py = y + UITheme.PAD - scrollY;

        // Subtitle
        g.setFont(UITheme.FONT_SMALL);
        g.setColor(UITheme.COLOR_TEXT_LIGHT);
        g.drawString("Farmasi / Apotek", cx, py, Graphics.TOP | Graphics.HCENTER);
        py += UITheme.FONT_SMALL.getHeight() + UITheme.PAD;

        if (selesaiList.size() == 0) {
            py += UITheme.PAD_LARGE;
            g.setFont(UITheme.FONT_BODY);
            g.setColor(UITheme.COLOR_TEXT_LIGHT);
            g.drawString("Belum ada antrean resep.", cx, py, Graphics.TOP | Graphics.HCENTER);
            py += UITheme.FONT_BODY.getHeight() + 4;
            g.drawString("Resep muncul setelah", cx, py, Graphics.TOP | Graphics.HCENTER);
            py += UITheme.FONT_BODY.getHeight() + 4;
            g.drawString("pasien diperiksa.", cx, py, Graphics.TOP | Graphics.HCENTER);

            maxScrollY = 0;
            resetClip(g);
            return;
        }

        // Prescription cards
        int cardX = UITheme.PAD;
        int cardW = width - UITheme.PAD * 2;
        int lineH = UITheme.FONT_BODY.getHeight() + 4;

        for (int i = 0; i < selesaiList.size(); i++) {
            Antrian a = (Antrian) selesaiList.elementAt(i);
            String nama = a.getPasien() != null && a.getPasien().getNama() != null
                          ? a.getPasien().getNama() : "Pasien";
            String noUrut = formatNoUrut(a.getNoUrut());
            String poli = a.getDokter() != null && a.getDokter().getSpesialisasi() != null
                          ? a.getDokter().getSpesialisasi() : "-";
            String dokter = a.getDokter() != null && a.getDokter().getNama() != null
                            ? a.getDokter().getNama() : "-";
            String resepStatus = "Selesai".equals(a.getStatus()) ? "Siap" : "Menunggu";
            int loket = (i % 3) + 1;

            int cardH = lineH * 5 + UITheme.PAD;
            UITheme.drawCard(g, cardX, py, cardW, cardH);

            int iy = py + UITheme.CARD_PAD;
            g.setFont(UITheme.FONT_BODY_BOLD);
            g.setColor(UITheme.COLOR_TEXT);
            g.drawString(nama, cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);
            iy += lineH;

            g.setFont(UITheme.FONT_BODY);
            g.drawString(noUrut + "  |  " + poli, cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);
            iy += lineH;
            g.drawString("Dokter: " + dokter, cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);
            iy += lineH;

            // Resep status badge
            g.drawString("Resep:", cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);
            int bx = cardX + UITheme.CARD_PAD + UITheme.FONT_BODY.stringWidth("Resep: ") + 4;
            UITheme.drawStatusBadge(g, bx, iy - 1, resepStatus);
            iy += lineH;

            g.setFont(UITheme.FONT_BODY);
            g.setColor(UITheme.COLOR_TEXT);
            g.drawString("Loket: " + loket, cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);

            py += cardH + UITheme.PAD;
        }

        // Total count
        g.setFont(UITheme.FONT_SMALL_BOLD);
        g.setColor(UITheme.COLOR_TEXT);
        g.drawString("Total: " + selesaiList.size() + " resep", cx, py, Graphics.TOP | Graphics.HCENTER);

        maxScrollY = Math.max(0, py + UITheme.PAD_LARGE + scrollY - contentY - contentH);
        resetClip(g);
    }

    public void keyPressed(int keyCode) {
        int gameAction = canvas.getGameAction(keyCode);
        if (gameAction == GameCanvas.UP) scrollUp();
        else if (gameAction == GameCanvas.DOWN) scrollDown();
        else if (keyCode == -7) {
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
