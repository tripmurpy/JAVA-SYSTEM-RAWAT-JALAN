package ui;

import javax.microedition.lcdui.*;
import model.Antrian;
import model.Pasien;
import model.Dokter;
import service.PembayaranService;

/**
 * Ticket confirmation — matches Stitch design #6 "Tiket Antrian".
 * Big queue number "A-042" style with poli info and estimated time.
 */
public class PasienKonfirmasiForm extends Form implements CommandListener {

    private Command cmdBayar;
    private Command cmdSelesai;
    private Antrian antrian;

    public PasienKonfirmasiForm(Antrian antrian, Pasien pasien, Dokter dokter) {
        super("Tiket Antrian");

        this.antrian = antrian;

        // ---- Ticket Header ----
        StringItem ticketTop = new StringItem(null,
            "\n"
          + "  +========================+\n"
          + "  |     TIKET ANTRIAN      |\n"
          + "  +========================+\n\n");
        ticketTop.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
        ticketTop.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(ticketTop);

        // ---- Big Queue Number ----
        String noUrutStr = formatNoUrut(antrian.getNoUrut());
        StringItem bigNumber = new StringItem(null,
            "        " + noUrutStr + "\n\n");
        bigNumber.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_BOLD, Font.SIZE_LARGE));
        bigNumber.setLayout(Item.LAYOUT_CENTER | Item.LAYOUT_NEWLINE_AFTER);
        append(bigNumber);

        // ---- Ticket Details ----
        StringItem details = new StringItem(null,
            "  +------------------------+\n"
          + "  | Poli    : " + padRight(dokter.getSpesialisasi(), 13) + "|\n"
          + "  | Dokter  : " + padRight(dokter.getNama(), 13) + "|\n"
          + "  | Pasien  : " + padRight(pasien.getNama(), 13) + "|\n"
          + "  | Biaya   : " + padRight(PembayaranService.formatRupiah(PembayaranService.hitungBiaya(dokter.getSpesialisasi())), 13) + "|\n"
          + "  +------------------------+\n\n");
        details.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_PLAIN, Font.SIZE_SMALL));
        details.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(details);

        // ---- Status ----
        StringItem status = new StringItem(null,
            "  Status: [Menunggu]\n\n");
        status.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
        status.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(status);

        // ---- Hint ----
        StringItem hint = new StringItem(null,
            "  Harap menunggu giliran\n"
          + "  Anda. Nomor akan\n"
          + "  dipanggil secara urut.\n");
        hint.setFont(Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_ITALIC, Font.SIZE_SMALL));
        hint.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(hint);

        // ---- Commands ----
        cmdBayar   = new Command("Bayar", Command.SCREEN, 1);
        cmdSelesai = new Command("Selesai", Command.OK, 2);
        addCommand(cmdBayar);
        addCommand(cmdSelesai);
        setCommandListener(this);
    }

    public void commandAction(Command c, Displayable d) {
        if (c == cmdBayar) {
            ScreenManager.show(new PembayaranMethodForm(antrian));
        } else if (c == cmdSelesai) {
            ScreenManager.show(new PasienMenuForm());
        }
    }

    /** Format queue number like "A - 042" */
    private String formatNoUrut(int no) {
        String num;
        if (no < 10)       num = "00" + no;
        else if (no < 100) num = "0" + no;
        else               num = String.valueOf(no);
        return "A - " + num;
    }

    /** Pad string to fixed length */
    private String padRight(String s, int len) {
        if (s == null) s = "";
        if (s.length() > len) s = s.substring(0, len);
        StringBuffer sb = new StringBuffer(s);
        while (sb.length() < len) {
            sb.append(' ');
        }
        return sb.toString();
    }
}
