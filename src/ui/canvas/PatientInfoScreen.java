package ui.canvas;

import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.game.GameCanvas;
import model.Antrian;
import model.Pasien;
import model.Pembayaran;
import service.PembayaranService;

/**
 * Patient Info screen — matches Stitch "Informasi Pasien" design #5.
 * Card layout with patient details, status badge, and payment status.
 */
public class PatientInfoScreen extends BaseScreen {

    private Antrian antrian;
    private Pasien pasien;
    private int posisi;
    private int total;
    private Pembayaran pembayaran;

    public PatientInfoScreen(Antrian antrian, Pasien pasien, int posisi, int total) {
        this.antrian = antrian;
        this.pasien = pasien;
        this.posisi = posisi;
        this.total = total;

        PembayaranService svc = new PembayaranService();
        this.pembayaran = svc.ambilByAntrianId(antrian.getIdAntrian());
    }

    public String getTitle() { return "Informasi Pasien"; }
    public String getLeftCommand() {
        return (pembayaran == null || !pembayaran.isStatusLunas()) ? "Bayar" : null;
    }
    public String getRightCommand() { return "Kembali"; }

    public void paint(Graphics g) {
        int y = drawFrame(g);
        setContentClip(g);

        int cx = width / 2;
        int py = y + UITheme.PAD - scrollY;

        // ---- Clinic logo ----
        g.setColor(UITheme.COLOR_BORDER);
        int iconSize = 24;
        int iconX = cx - iconSize / 2;
        g.fillRect(iconX + 7, py, 10, iconSize);
        g.fillRect(iconX, py + 7, iconSize, 10);
        g.drawRect(iconX - 3, py - 3, iconSize + 6, iconSize + 6);
        py += iconSize + 4;

        g.setFont(UITheme.FONT_SMALL_BOLD);
        g.setColor(UITheme.COLOR_TEXT);
        g.drawString("Klinik Sehat", cx, py, Graphics.TOP | Graphics.HCENTER);
        py += UITheme.FONT_SMALL_BOLD.getHeight();
        g.drawString("Sejahtera", cx, py, Graphics.TOP | Graphics.HCENTER);
        py += UITheme.FONT_SMALL_BOLD.getHeight() + UITheme.PAD;

        // ---- Info Card ----
        String nama = pasien.getNama() != null ? pasien.getNama() : "-";
        String noUrut = formatNoUrut(antrian.getNoUrut());
        String status = antrian.getStatus() != null ? antrian.getStatus() : "-";
        String dokter = antrian.getDokter() != null && antrian.getDokter().getNama() != null
                        ? antrian.getDokter().getNama() : "-";
        String poli = antrian.getDokter() != null && antrian.getDokter().getSpesialisasi() != null
                      ? antrian.getDokter().getSpesialisasi() : "-";

        int cardX = UITheme.PAD;
        int cardW = width - UITheme.PAD * 2;
        int lineH = UITheme.FONT_BODY.getHeight() + 6;
        int cardH = lineH * 6 + UITheme.PAD * 2;

        // Title above card
        g.setFont(UITheme.FONT_BODY_BOLD);
        g.setColor(UITheme.COLOR_TEXT);
        g.drawString("INFORMASI PASIEN", cx, py, Graphics.TOP | Graphics.HCENTER);
        py += UITheme.FONT_BODY_BOLD.getHeight() + UITheme.PAD_SMALL;

        UITheme.drawCard(g, cardX, py, cardW, cardH);

        int iy = py + UITheme.CARD_PAD;
        g.setFont(UITheme.FONT_BODY);
        g.setColor(UITheme.COLOR_TEXT);

        g.drawString("Nama:", cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);
        iy += lineH;
        g.setFont(UITheme.FONT_BODY_BOLD);
        g.drawString(nama, cardX + UITheme.CARD_PAD + 4, iy, Graphics.TOP | Graphics.LEFT);
        iy += lineH;

        g.setFont(UITheme.FONT_BODY);
        g.drawString("No. Antrian: " + noUrut, cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);
        iy += lineH;

        g.drawString("Status:", cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);
        // Draw status badge inline
        int badgeX = cardX + UITheme.CARD_PAD + UITheme.FONT_BODY.stringWidth("Status: ") + 4;
        UITheme.drawStatusBadge(g, badgeX, iy - 1, status);
        iy += lineH;

        g.setFont(UITheme.FONT_BODY);
        g.setColor(UITheme.COLOR_TEXT);
        g.drawString("Dokter: " + dokter, cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);
        iy += lineH;
        g.drawString("Keluhan:", cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);

        py += cardH + UITheme.PAD;

        // ---- Queue Position ----
        if ("Menunggu".equals(status) && posisi > 0) {
            g.setFont(UITheme.FONT_BODY_BOLD);
            g.setColor(UITheme.COLOR_TEXT);
            g.drawString("Posisi: " + posisi + " dari " + total, cx, py, Graphics.TOP | Graphics.HCENTER);
            py += UITheme.FONT_BODY_BOLD.getHeight() + UITheme.PAD;
        }

        // ---- Payment Status ----
        String bayarStatus = "Belum Bayar";
        if (pembayaran != null && pembayaran.isStatusLunas()) {
            bayarStatus = "Lunas";
        }
        g.setFont(UITheme.FONT_BODY);
        g.setColor(UITheme.COLOR_TEXT);
        g.drawString("Pembayaran:", cardX, py, Graphics.TOP | Graphics.LEFT);
        int bx = cardX + UITheme.FONT_BODY.stringWidth("Pembayaran: ") + 4;
        UITheme.drawStatusBadge(g, bx, py - 1, bayarStatus);

        maxScrollY = Math.max(0, py + UITheme.PAD_LARGE + scrollY - contentY - contentH);
        resetClip(g);
    }

    public void keyPressed(int keyCode) {
        int gameAction = canvas.getGameAction(keyCode);

        if (gameAction == GameCanvas.UP) scrollUp();
        else if (gameAction == GameCanvas.DOWN) scrollDown();
        else if (keyCode == -6) { // Bayar
            if (pembayaran == null || !pembayaran.isStatusLunas()) {
                canvas.showScreen(new PaymentMethodScreen(antrian));
            }
        } else if (keyCode == -7) { // Kembali
            canvas.showScreen(new PatientMenuScreen());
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
