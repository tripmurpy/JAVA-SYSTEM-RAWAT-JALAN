package ui;

import javax.microedition.lcdui.*;
import model.Antrian;
import model.Pasien;
import model.Pembayaran;
import service.PembayaranService;

/**
 * Patient status — matches Stitch design #5 "Informasi Pasien".
 * Clean card layout with field labels, bordered sections, and payment status.
 */
public class PasienStatusForm extends Form implements CommandListener {

    private Command cmdKembali;
    private Command cmdBayar;
    private Antrian antrian;

    public PasienStatusForm(Antrian antrian, Pasien pasien, int posisi, int total) {
        super("Informasi Pasien");

        this.antrian = antrian;

        // ---- Header Card ----
        StringItem header = new StringItem(null,
            "\n"
          + "  +==  INFORMASI PASIEN  ==+\n\n");
        header.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
        header.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(header);

        // ---- Patient Info Card ----
        String nama = pasien.getNama() != null ? pasien.getNama() : "-";
        String noUrut = formatNoUrut(antrian.getNoUrut());
        String status = antrian.getStatus() != null ? antrian.getStatus() : "-";
        String dokter = antrian.getDokter() != null && antrian.getDokter().getNama() != null
                        ? antrian.getDokter().getNama() : "-";
        String poli = antrian.getDokter() != null && antrian.getDokter().getSpesialisasi() != null
                      ? antrian.getDokter().getSpesialisasi() : "-";

        StringItem info = new StringItem(null,
            "  +------------------------+\n"
          + "  | Nama:                  |\n"
          + "  |  " + nama + "\n"
          + "  |                        |\n"
          + "  | No. Antrian:           |\n"
          + "  |  " + noUrut + "\n"
          + "  |                        |\n"
          + "  | Status:                |\n"
          + "  |  [" + status + "]\n"
          + "  |                        |\n"
          + "  | Poli:                  |\n"
          + "  |  " + poli + "\n"
          + "  |                        |\n"
          + "  | Dokter:                |\n"
          + "  |  " + dokter + "\n"
          + "  +------------------------+\n\n");
        info.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_PLAIN, Font.SIZE_SMALL));
        info.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(info);

        // ---- Queue position ----
        if ("Menunggu".equals(status) && posisi > 0) {
            StringItem posisiInfo = new StringItem(null,
                "  Posisi Anda: " + posisi + " dari " + total + "\n\n");
            posisiInfo.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
            posisiInfo.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
            append(posisiInfo);
        }

        // ---- Payment status ----
        PembayaranService pembSvc = new PembayaranService();
        Pembayaran pembayaran = pembSvc.ambilByAntrianId(antrian.getIdAntrian());

        String pembayaranStatus = "Belum Bayar";
        if (pembayaran != null && pembayaran.isStatusLunas()) {
            pembayaranStatus = "Lunas";
        }

        StringItem payInfo = new StringItem(null,
            "  +---  PEMBAYARAN  ------+\n"
          + "  | Status: [" + pembayaranStatus + "]\n"
          + "  +-----------------------+\n\n");
        payInfo.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_PLAIN, Font.SIZE_SMALL));
        payInfo.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(payInfo);

        // ---- Commands ----
        cmdBayar   = new Command("Bayar", Command.SCREEN, 1);
        cmdKembali = new Command("Kembali", Command.BACK, 2);
        if (pembayaran == null || !pembayaran.isStatusLunas()) {
            addCommand(cmdBayar);
        }
        addCommand(cmdKembali);
        setCommandListener(this);
    }

    public void commandAction(Command c, Displayable d) {
        if (c == cmdBayar) {
            ScreenManager.show(new PembayaranMethodForm(antrian));
        } else if (c == cmdKembali) {
            ScreenManager.show(new PasienMenuForm());
        }
    }

    private String formatNoUrut(int no) {
        String num;
        if (no < 10)       num = "00" + no;
        else if (no < 100) num = "0" + no;
        else               num = String.valueOf(no);
        return "#" + num;
    }
}
