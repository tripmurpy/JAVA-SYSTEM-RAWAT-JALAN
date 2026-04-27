package ui.canvas;

import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.game.GameCanvas;
import model.Antrian;
import model.Pasien;
import model.Dokter;
import service.PembayaranService;

/**
 * Ticket Screen — matches Stitch "Tiket Antrian" design #6.
 * Shows big "A-042" queue number, poli info, time, PIN.
 */
public class TicketScreen extends BaseScreen {

    private Antrian antrian;
    private Pasien pasien;
    private Dokter dokter;

    public TicketScreen(Antrian antrian, Pasien pasien, Dokter dokter) {
        this.antrian = antrian;
        this.pasien = pasien;
        this.dokter = dokter;
    }

    public String getTitle() { return "Tiket Antrian"; }
    public String getLeftCommand() { return "Bayar"; }
    public String getRightCommand() { return "Selesai"; }

    public void paint(Graphics g) {
        int y = drawFrame(g);
        setContentClip(g);

        int cx = width / 2;
        int py = y + UITheme.PAD - scrollY;

        // ---- Big Queue Number ----
        String noUrut = formatNoUrut(antrian.getNoUrut());
        g.setFont(UITheme.FONT_LARGE_BOLD);
        g.setColor(UITheme.COLOR_TEXT);

        // Draw the number extra large (simulate by drawing twice)
        g.drawString(noUrut, cx, py, Graphics.TOP | Graphics.HCENTER);
        // Draw it again offset by 1px for bolder effect
        g.drawString(noUrut, cx + 1, py, Graphics.TOP | Graphics.HCENTER);
        g.drawString(noUrut, cx, py + 1, Graphics.TOP | Graphics.HCENTER);

        py += UITheme.FONT_LARGE_BOLD.getHeight() + UITheme.PAD_LARGE;

        // ---- Details Card ----
        int cardX = UITheme.PAD;
        int cardW = width - UITheme.PAD * 2;

        String poli = dokter.getSpesialisasi() != null ? dokter.getSpesialisasi() : "-";
        String dokterNama = dokter.getNama() != null ? dokter.getNama() : "-";
        String biaya = PembayaranService.formatRupiah(
            PembayaranService.hitungBiaya(poli));

        // Calculate card height
        int lineH = UITheme.FONT_BODY.getHeight() + 4;
        int cardH = lineH * 4 + UITheme.PAD * 2;
        UITheme.drawCard(g, cardX, py, cardW, cardH);

        int iy = py + UITheme.CARD_PAD;
        g.setFont(UITheme.FONT_BODY);
        g.setColor(UITheme.COLOR_TEXT);
        g.drawString("Poliklinik: " + poli, cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);
        iy += lineH;
        g.drawString("Dokter: " + dokterNama, cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);
        iy += lineH;
        g.drawString("Pasien: " + pasien.getNama(), cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);
        iy += lineH;
        g.drawString("Biaya: " + biaya, cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);

        py += cardH + UITheme.PAD;

        // ---- Status badge ----
        UITheme.drawStatusBadge(g, cardX, py, "Menunggu");
        py += UITheme.FONT_SMALL_BOLD.getHeight() + UITheme.PAD_LARGE;

        // ---- Hint ----
        g.setFont(UITheme.FONT_SMALL);
        g.setColor(UITheme.COLOR_TEXT_LIGHT);
        g.drawString("Harap Menunggu Giliran Anda", cx, py, Graphics.TOP | Graphics.HCENTER);

        maxScrollY = Math.max(0, py + UITheme.FONT_SMALL.getHeight() + scrollY - contentY - contentH);
        resetClip(g);
    }

    public void keyPressed(int keyCode) {
        int gameAction = canvas.getGameAction(keyCode);

        if (keyCode == -6 || (gameAction == GameCanvas.FIRE && selectedIndex == 0)) {
            // Bayar
            canvas.showScreen(new PaymentMethodScreen(antrian));
        } else if (keyCode == -7) {
            // Selesai → back to patient menu
            canvas.showScreen(new PatientMenuScreen());
        }
    }

    private String formatNoUrut(int no) {
        String num;
        if (no < 10) num = "00" + no;
        else if (no < 100) num = "0" + no;
        else num = String.valueOf(no);
        return "A-" + num;
    }
}
