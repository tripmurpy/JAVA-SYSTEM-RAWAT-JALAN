package ui.canvas;

import java.util.Vector;
import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.game.GameCanvas;
import model.Antrian;
import service.AntrianService;

/**
 * Monitor Pasien — matches Stitch design #10.
 * Admin view of all patients with card-style items.
 */
public class QueueListScreen extends BaseScreen {

    private Vector daftarAntrian;

    public QueueListScreen() {
        loadData();
    }

    private void loadData() {
        AntrianService svc = new AntrianService();
        daftarAntrian = svc.ambilSemuaAntrian();
        itemCount = daftarAntrian.size();
        selectedIndex = Math.min(selectedIndex, Math.max(0, itemCount - 1));
    }

    public String getTitle() { return "Monitor Pasien"; }
    public String getLeftCommand() { return "Detail"; }
    public String getRightCommand() { return "Kembali"; }

    public void paint(Graphics g) {
        int y = drawFrame(g);
        setContentClip(g);

        int cx = width / 2;
        int py = y + UITheme.PAD - scrollY;

        // ---- Count badge ----
        g.setFont(UITheme.FONT_SMALL_BOLD);
        g.setColor(UITheme.COLOR_TEXT);
        g.drawString(daftarAntrian.size() + " Pasien Terdaftar", cx, py, Graphics.TOP | Graphics.HCENTER);
        py += UITheme.FONT_SMALL_BOLD.getHeight() + UITheme.PAD;

        if (daftarAntrian.size() == 0) {
            py += UITheme.PAD_LARGE;
            g.setFont(UITheme.FONT_BODY);
            g.setColor(UITheme.COLOR_TEXT_LIGHT);
            g.drawString("Belum ada antrian.", cx, py, Graphics.TOP | Graphics.HCENTER);
            maxScrollY = 0;
            resetClip(g);
            return;
        }

        // ---- Patient Cards ----
        int cardX = UITheme.PAD;
        int cardW = width - UITheme.PAD * 2;
        int lineH = UITheme.FONT_BODY.getHeight() + 4;

        for (int i = 0; i < daftarAntrian.size(); i++) {
            Antrian a = (Antrian) daftarAntrian.elementAt(i);
            String nama = a.getPasien() != null && a.getPasien().getNama() != null
                          ? a.getPasien().getNama() : "Pasien";
            String noUrut = formatNoUrut(a.getNoUrut());
            String status = a.getStatus() != null ? a.getStatus() : "-";
            String poli = a.getDokter() != null && a.getDokter().getSpesialisasi() != null
                          ? a.getDokter().getSpesialisasi() : "-";

            boolean selected = (i == selectedIndex);
            int cardH = lineH * 3 + UITheme.PAD + UITheme.FONT_SMALL_BOLD.getHeight() + 4;

            // Draw card with selection highlight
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
            g.drawString(noUrut + "  |  " + poli, cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);
            iy += lineH;

            // Status badge
            UITheme.drawStatusBadge(g, cardX + UITheme.CARD_PAD, iy, status);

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
            if (selectedIndex >= 0 && selectedIndex < daftarAntrian.size()) {
                Antrian a = (Antrian) daftarAntrian.elementAt(selectedIndex);
                canvas.showScreen(new PatientDetailScreen(a));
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
