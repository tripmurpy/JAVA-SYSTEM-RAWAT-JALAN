package ui.canvas;

import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Alert;
import javax.microedition.lcdui.AlertType;
import javax.microedition.lcdui.game.GameCanvas;
import model.Pasien;
import model.Dokter;
import model.Antrian;
import service.AntrianService;
import service.PembayaranService;
import storage.DokterStorage;
import ui.ScreenManager;

/**
 * Poli Selection — matches Stitch "Ambil Antrian" design.
 * Numbered list: Umum, Gigi, Anak, Kandungan.
 */
public class PoliSelectScreen extends BaseScreen {

    private static final String[] POLI_NAMES = {"Umum", "Gigi", "Anak", "Kandungan"};
    private Pasien pasien;

    public PoliSelectScreen(Pasien pasien) {
        this.pasien = pasien;
        itemCount = POLI_NAMES.length;
    }

    public String getTitle() { return "Ambil Antrian"; }
    public String getLeftCommand() { return "Ambil"; }
    public String getRightCommand() { return "Kembali"; }

    public void paint(Graphics g) {
        int y = drawFrame(g);
        setContentClip(g);

        int cx = width / 2;
        int py = y + UITheme.PAD_LARGE - scrollY;

        // Subtitle
        g.setFont(UITheme.FONT_SMALL);
        g.setColor(UITheme.COLOR_TEXT_LIGHT);
        g.drawString("Pilih Poli Anda", cx, py, Graphics.TOP | Graphics.HCENTER);
        py += UITheme.FONT_SMALL.getHeight() + UITheme.PAD;

        // Poli items
        int itemW = width - UITheme.PAD * 2;
        int itemH = UITheme.FONT_BODY_BOLD.getHeight() + UITheme.PAD * 2;

        for (int i = 0; i < POLI_NAMES.length; i++) {
            String label = (i + 1) + ". " + POLI_NAMES[i];
            UITheme.drawSelectableItem(g,
                UITheme.PAD, py, itemW, itemH,
                label, i == selectedIndex);
            py += itemH + UITheme.PAD_SMALL;
        }

        maxScrollY = Math.max(0, py + scrollY - contentY - contentH);
        resetClip(g);
    }

    public void keyPressed(int keyCode) {
        int gameAction = canvas.getGameAction(keyCode);

        if (gameAction == GameCanvas.UP) {
            selectUp();
        } else if (gameAction == GameCanvas.DOWN) {
            selectDown();
        } else if (gameAction == GameCanvas.FIRE || keyCode == -5 || keyCode == -6) {
            daftarAntrian(POLI_NAMES[selectedIndex]);
        } else if (keyCode == -7) {
            canvas.showScreen(new PatientSelectScreen(false));
        }
    }

    private void daftarAntrian(String poli) {
        DokterStorage dokterStorage = new DokterStorage();
        Dokter dokter = dokterStorage.ambilBySpesialisasi(poli);

        if (dokter == null) {
            Alert alert = new Alert("Tidak Tersedia",
                "Maaf, tidak ada dokter\nuntuk Poli " + poli + ".",
                null, AlertType.WARNING);
            alert.setTimeout(3000);
            ScreenManager.showAlert(alert, canvas);
            return;
        }

        AntrianService svc = new AntrianService();
        Antrian antrian = svc.buatAntrian(pasien, dokter);

        double biaya = PembayaranService.hitungBiaya(poli);
        PembayaranService pembayaranSvc = new PembayaranService();
        pembayaranSvc.buatPembayaran(antrian, biaya);

        canvas.showScreen(new TicketScreen(antrian, pasien, dokter));
    }
}
