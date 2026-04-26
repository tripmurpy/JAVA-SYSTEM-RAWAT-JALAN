package ui;

import javax.microedition.lcdui.*;
import model.Antrian;
import model.Pasien;

/**
 * Patient status view — shows queue position and current status.
 * Clean, like an airport flight status board.
 */
public class PasienStatusForm extends Form implements CommandListener {

    private Command cmdKembali;

    public PasienStatusForm(Antrian antrian, Pasien pasien, int posisi, int totalMenunggu) {
        super("Status Antrian");

        // Status icon + label
        String statusLabel;
        String statusEmoji;
        String statusMsg;

        String status = antrian.getStatus();
        if ("Menunggu".equals(status)) {
            statusEmoji = "[..]";
            statusLabel = "MENUNGGU";
            statusMsg = "Anda berada di posisi " + posisi
                + " dari " + totalMenunggu + " orang.\n"
                + "Mohon tunggu panggilan.";
        } else if ("Diperiksa".equals(status)) {
            statusEmoji = "[>>]";
            statusLabel = "SEDANG DIPERIKSA";
            statusMsg = "Silakan masuk ke ruang\n"
                + "periksa dokter.";
        } else {
            statusEmoji = "[OK]";
            statusLabel = "SELESAI";
            statusMsg = "Pemeriksaan sudah selesai.\n"
                + "Terima kasih.";
        }

        // --- Queue card ---
        StringItem header = new StringItem(null,
            "\n"
          + "  ========================\n"
          + "       NOMOR ANDA\n"
          + "  ========================\n\n");
        header.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
        append(header);

        StringItem bigNumber = new StringItem(null,
            "            " + antrian.getNoUrut() + "\n\n");
        bigNumber.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_BOLD, Font.SIZE_LARGE));
        append(bigNumber);

        // Status badge
        StringItem badge = new StringItem(null,
            "     " + statusEmoji + " " + statusLabel + "\n\n");
        badge.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
        append(badge);

        // Divider
        StringItem div = new StringItem(null,
            "  ------------------------\n\n");
        div.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_PLAIN, Font.SIZE_SMALL));
        append(div);

        // Details
        StringItem details = new StringItem(null,
            "  Nama   : " + pasien.getNama() + "\n"
          + "  Dokter : " + antrian.getDokter().getNama() + "\n\n");
        details.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_PLAIN, Font.SIZE_MEDIUM));
        append(details);

        // Status message
        StringItem msg = new StringItem(null,
            "  " + statusMsg + "\n");
        msg.setFont(Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_ITALIC, Font.SIZE_SMALL));
        append(msg);

        // Command
        cmdKembali = new Command("Kembali", Command.BACK, 1);
        addCommand(cmdKembali);
        setCommandListener(this);
    }

    public void commandAction(Command c, Displayable d) {
        if (c == cmdKembali) {
            ScreenManager.show(new PasienMenuForm());
        }
    }
}
