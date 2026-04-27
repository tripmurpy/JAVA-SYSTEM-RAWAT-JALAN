package ui.canvas;

import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Alert;
import javax.microedition.lcdui.AlertType;
import javax.microedition.lcdui.game.GameCanvas;
import model.Antrian;
import model.Pembayaran;
import service.AntrianService;
import service.PembayaranService;
import ui.ScreenManager;

/**
 * Detail Pasien — matches Stitch designs #12/#13.
 * Full patient detail with status actions and payment controls.
 */
public class PatientDetailScreen extends BaseScreen {

    private Antrian antrian;
    private Pembayaran pembayaran;
    private static final String[] ACTIONS = {
        "1. Ubah: Menunggu",
        "2. Ubah: Diperiksa",
        "3. Ubah: Selesai",
        "4. Kelola Pembayaran"
    };

    public PatientDetailScreen(Antrian antrian) {
        this.antrian = antrian;
        PembayaranService svc = new PembayaranService();
        this.pembayaran = svc.ambilByAntrianId(antrian.getIdAntrian());
        itemCount = ACTIONS.length;
    }

    public String getTitle() { return "Detail Pasien"; }
    public String getLeftCommand() { return "Pilih"; }
    public String getRightCommand() { return "Kembali"; }

    public void paint(Graphics g) {
        int y = drawFrame(g);
        setContentClip(g);

        int cx = width / 2;
        int py = y + UITheme.PAD - scrollY;

        // ---- Patient Card ----
        String nama = antrian.getPasien() != null && antrian.getPasien().getNama() != null
                      ? antrian.getPasien().getNama() : "-";
        String noUrut = formatNoUrut(antrian.getNoUrut());
        String status = antrian.getStatus() != null ? antrian.getStatus() : "-";
        String dokter = antrian.getDokter() != null && antrian.getDokter().getNama() != null
                        ? antrian.getDokter().getNama() : "-";
        String poli = antrian.getDokter() != null && antrian.getDokter().getSpesialisasi() != null
                      ? antrian.getDokter().getSpesialisasi() : "-";

        int cardX = UITheme.PAD;
        int cardW = width - UITheme.PAD * 2;
        int lineH = UITheme.FONT_BODY.getHeight() + 4;
        int cardH = lineH * 5 + UITheme.PAD * 2;

        UITheme.drawCard(g, cardX, py, cardW, cardH);
        int iy = py + UITheme.CARD_PAD;

        g.setFont(UITheme.FONT_BODY);
        g.setColor(UITheme.COLOR_TEXT);
        g.drawString("Nama: " + nama, cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);
        iy += lineH;
        g.drawString("No. Antrian: " + noUrut, cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);
        iy += lineH;

        g.drawString("Status:", cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);
        int bx = cardX + UITheme.CARD_PAD + UITheme.FONT_BODY.stringWidth("Status: ") + 4;
        UITheme.drawStatusBadge(g, bx, iy - 1, status);
        iy += lineH;

        g.setFont(UITheme.FONT_BODY);
        g.setColor(UITheme.COLOR_TEXT);
        g.drawString("Dokter: " + dokter, cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);
        iy += lineH;
        g.drawString("Poli: " + poli, cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);

        py += cardH + UITheme.PAD;

        // ---- Payment Info ----
        String bayarStatus = "Belum Bayar";
        String biaya = "-";
        if (pembayaran != null) {
            bayarStatus = pembayaran.isStatusLunas() ? "Lunas" : "Belum Bayar";
            biaya = PembayaranService.formatRupiah(pembayaran.getTotalBiaya());
        }

        int payH = lineH * 2 + UITheme.PAD;
        UITheme.drawCard(g, cardX, py, cardW, payH);
        iy = py + UITheme.CARD_PAD;
        g.setFont(UITheme.FONT_BODY);
        g.setColor(UITheme.COLOR_TEXT);
        g.drawString("Biaya: " + biaya, cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);
        iy += lineH;
        g.drawString("Bayar:", cardX + UITheme.CARD_PAD, iy, Graphics.TOP | Graphics.LEFT);
        bx = cardX + UITheme.CARD_PAD + UITheme.FONT_BODY.stringWidth("Bayar: ") + 4;
        UITheme.drawStatusBadge(g, bx, iy - 1, bayarStatus);

        py += payH + UITheme.PAD;

        // ---- Divider ----
        UITheme.drawDivider(g, UITheme.PAD, py, width - UITheme.PAD * 2);
        py += UITheme.PAD;

        // ---- Action Items ----
        g.setFont(UITheme.FONT_SMALL_BOLD);
        g.setColor(UITheme.COLOR_TEXT);
        g.drawString("UBAH STATUS:", UITheme.PAD, py, Graphics.TOP | Graphics.LEFT);
        py += UITheme.FONT_SMALL_BOLD.getHeight() + UITheme.PAD_SMALL;

        int itemW = width - UITheme.PAD * 2;
        int itemH = UITheme.FONT_BODY_BOLD.getHeight() + UITheme.PAD * 2;

        for (int i = 0; i < ACTIONS.length; i++) {
            UITheme.drawSelectableItem(g,
                UITheme.PAD, py, itemW, itemH,
                ACTIONS[i], i == selectedIndex);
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
            handleAction();
        } else if (keyCode == -7) {
            canvas.showScreen(new QueueListScreen());
        }
    }

    private void handleAction() {
        switch (selectedIndex) {
            case 0: ubahStatus("Menunggu"); break;
            case 1: ubahStatus("Diperiksa"); break;
            case 2: ubahStatus("Selesai"); break;
            case 3: kelolaPayment(); break;
        }
    }

    private void ubahStatus(String statusBaru) {
        AntrianService svc = new AntrianService();
        svc.ubahStatus(antrian.getIdAntrian(), statusBaru);
        antrian.setStatus(statusBaru);

        Alert alert = new Alert("Berhasil",
            "Status: [" + statusBaru + "]", null, AlertType.INFO);
        alert.setTimeout(2000);
        ScreenManager.showAlert(alert, canvas);
        canvas.showScreen(new QueueListScreen());
    }

    private void kelolaPayment() {
        if (pembayaran != null) {
            canvas.showScreen(new ManagePaymentScreen(pembayaran, antrian));
        } else {
            Alert alert = new Alert("Info",
                "Belum ada data\npembayaran.", null, AlertType.INFO);
            alert.setTimeout(2000);
            ScreenManager.showAlert(alert, canvas);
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
