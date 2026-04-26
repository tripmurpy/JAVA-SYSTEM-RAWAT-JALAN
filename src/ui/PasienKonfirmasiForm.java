package ui;

import javax.microedition.lcdui.*;
import model.Antrian;
import model.Pasien;
import model.Dokter;

/**
 * Confirmation screen — shows queue number BIG and clear.
 * Like a boarding pass. One glance, all the info you need.
 */
public class PasienKonfirmasiForm extends Form implements CommandListener {

    private Command cmdSelesai;

    public PasienKonfirmasiForm(Antrian antrian, Pasien pasien, Dokter dokter) {
        super("Antrian Terdaftar");

        // Big queue number
        StringItem noUrut = new StringItem(null,
            "\n"
          + "  ========================\n"
          + "       NOMOR ANTRIAN\n"
          + "  ========================\n\n");
        noUrut.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
        append(noUrut);

        // The actual number — as large as possible
        StringItem bigNumber = new StringItem(null,
            "            " + antrian.getNoUrut() + "\n\n");
        bigNumber.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_BOLD, Font.SIZE_LARGE));
        append(bigNumber);

        // Divider
        StringItem divider = new StringItem(null,
            "  ------------------------\n\n");
        divider.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_PLAIN, Font.SIZE_SMALL));
        append(divider);

        // Details
        StringItem details = new StringItem(null,
            "  Pasien  : " + pasien.getNama() + "\n"
          + "  Dokter  : " + dokter.getNama() + "\n"
          + "  Spesial : " + dokter.getSpesialisasi() + "\n"
          + "  Status  : Menunggu\n\n");
        details.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_PLAIN, Font.SIZE_MEDIUM));
        append(details);

        // Footer message
        StringItem footer = new StringItem(null,
            "  Silakan duduk dan tunggu\n"
          + "  panggilan nomor Anda.\n");
        footer.setFont(Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_ITALIC, Font.SIZE_SMALL));
        append(footer);

        // Command
        cmdSelesai = new Command("Selesai", Command.OK, 1);
        addCommand(cmdSelesai);
        setCommandListener(this);
    }

    public void commandAction(Command c, Displayable d) {
        if (c == cmdSelesai) {
            ScreenManager.show(new PasienMenuForm());
        }
    }
}
