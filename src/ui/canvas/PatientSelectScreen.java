package ui.canvas;

import java.util.Vector;
import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.game.GameCanvas;
import model.Pasien;
import storage.PasienStorage;

/**
 * Patient Select Screen — "Siapa Anda?" list.
 * Used for both "Daftar Antrian" and "Cek Antrian" flows.
 */
public class PatientSelectScreen extends BaseScreen {

    private Vector daftarPasien;
    private boolean isCekAntrian; // true = check queue, false = register

    public PatientSelectScreen(boolean isCekAntrian) {
        this.isCekAntrian = isCekAntrian;
        PasienStorage storage = new PasienStorage();
        daftarPasien = storage.ambilSemua();
        itemCount = daftarPasien.size();
    }

    public String getTitle() { return "Siapa Anda?"; }
    public String getLeftCommand() { return "Pilih"; }
    public String getRightCommand() { return "Kembali"; }

    public void paint(Graphics g) {
        int y = drawFrame(g);
        setContentClip(g);

        int cx = width / 2;
        int py = y + UITheme.PAD - scrollY;

        // Subtitle
        g.setFont(UITheme.FONT_SMALL);
        g.setColor(UITheme.COLOR_TEXT_LIGHT);
        String hint = isCekAntrian ? "Pilih nama untuk cek antrian" : "Pilih identitas Anda";
        g.drawString(hint, cx, py, Graphics.TOP | Graphics.HCENTER);
        py += UITheme.FONT_SMALL.getHeight() + UITheme.PAD;

        // Patient list items
        int itemW = width - UITheme.PAD * 2;
        int itemH = UITheme.FONT_BODY_BOLD.getHeight() + UITheme.PAD * 2;

        for (int i = 0; i < daftarPasien.size(); i++) {
            Pasien p = (Pasien) daftarPasien.elementAt(i);
            String label = (i + 1) + ". " + p.getNama();
            UITheme.drawSelectableItem(g,
                UITheme.PAD, py, itemW, itemH,
                label, i == selectedIndex);
            py += itemH + UITheme.PAD_SMALL;
        }

        if (daftarPasien.size() == 0) {
            g.setFont(UITheme.FONT_BODY);
            g.setColor(UITheme.COLOR_TEXT_LIGHT);
            g.drawString("Tidak ada data pasien.", cx, py, Graphics.TOP | Graphics.HCENTER);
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
            if (selectedIndex >= 0 && selectedIndex < daftarPasien.size()) {
                Pasien pasien = (Pasien) daftarPasien.elementAt(selectedIndex);
                if (isCekAntrian) {
                    canvas.showScreen(new PatientCheckScreen(pasien));
                } else {
                    canvas.showScreen(new PoliSelectScreen(pasien));
                }
            }
        } else if (keyCode == -7) { // Kembali
            canvas.showScreen(new PatientMenuScreen());
        }
    }
}
