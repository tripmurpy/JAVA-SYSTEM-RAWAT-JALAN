package ui.canvas;

import java.util.Vector;
import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Alert;
import javax.microedition.lcdui.AlertType;
import javax.microedition.lcdui.game.GameCanvas;
import model.Pasien;
import model.Antrian;
import service.AntrianService;
import ui.ScreenManager;

/**
 * Patient Check Queue screen — finds patient's active queue and shows status.
 */
public class PatientCheckScreen extends BaseScreen {

    private Pasien pasien;
    private Antrian found;
    private int posisi;
    private int totalMenunggu;

    public PatientCheckScreen(Pasien pasien) {
        this.pasien = pasien;
        findAntrian();
    }

    private void findAntrian() {
        AntrianService svc = new AntrianService();
        Vector semua = svc.ambilSemuaAntrian();

        found = null;
        posisi = 0;
        totalMenunggu = 0;

        for (int i = 0; i < semua.size(); i++) {
            Antrian a = (Antrian) semua.elementAt(i);
            if ("Menunggu".equals(a.getStatus())) {
                totalMenunggu++;
            }
            if (a.getPasien().getIdPasien().equals(pasien.getIdPasien())) {
                if (!"Selesai".equals(a.getStatus())) {
                    found = a;
                    if ("Menunggu".equals(a.getStatus())) {
                        posisi = totalMenunggu;
                    }
                }
            }
        }
    }

    public String getTitle() { return "Status Antrian"; }
    public String getLeftCommand() {
        return found != null ? "Bayar" : null;
    }
    public String getRightCommand() { return "Kembali"; }

    public void onShow() {
        super.onShow();
        if (found != null) {
            canvas.showScreen(new PatientInfoScreen(found, pasien, posisi, totalMenunggu));
        }
    }

    public void paint(Graphics g) {
        int y = drawFrame(g);
        setContentClip(g);

        int cx = width / 2;
        int py = y + UITheme.PAD - scrollY;

        if (found == null) {
            // No active queue
            py += UITheme.PAD_LARGE;
            g.setFont(UITheme.FONT_BODY_BOLD);
            g.setColor(UITheme.COLOR_TEXT);
            g.drawString("Tidak Ada Antrian", cx, py, Graphics.TOP | Graphics.HCENTER);
            py += UITheme.FONT_BODY_BOLD.getHeight() + UITheme.PAD;

            g.setFont(UITheme.FONT_BODY);
            g.setColor(UITheme.COLOR_TEXT_LIGHT);
            g.drawString("Hai " + pasien.getNama() + ",", cx, py, Graphics.TOP | Graphics.HCENTER);
            py += UITheme.FONT_BODY.getHeight() + 4;
            g.drawString("Anda belum terdaftar", cx, py, Graphics.TOP | Graphics.HCENTER);
            py += UITheme.FONT_BODY.getHeight() + 4;
            g.drawString("dalam antrian hari ini.", cx, py, Graphics.TOP | Graphics.HCENTER);

            resetClip(g);
        }
    }

    public void keyPressed(int keyCode) {
        if (keyCode == -7) { // Kembali
            canvas.showScreen(new PatientMenuScreen());
        }
    }
}
