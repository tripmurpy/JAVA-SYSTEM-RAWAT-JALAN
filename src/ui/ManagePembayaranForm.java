package ui;

import javax.microedition.lcdui.*;
import model.Pembayaran;
import model.Antrian;
import service.PembayaranService;

/**
 * Manage Pembayaran — matches Stitch design #8.
 * Admin sets payment status (Belum Bayar / Lunas / Menunggu Verifikasi).
 */
public class ManagePembayaranForm extends Form implements CommandListener {

    private Pembayaran pembayaran;
    private Antrian antrian;
    private Command cmdBelumBayar;
    private Command cmdLunas;
    private Command cmdVerifikasi;
    private Command cmdKembali;

    public ManagePembayaranForm(Pembayaran pembayaran, Antrian antrian) {
        super("Manage Pembayaran");

        this.pembayaran = pembayaran;
        this.antrian = antrian;

        String nama = antrian.getPasien() != null && antrian.getPasien().getNama() != null
                      ? antrian.getPasien().getNama() : "-";
        String noUrut = formatNoUrut(antrian.getNoUrut());

        // ---- Header ----
        StringItem header = new StringItem(null,
            "\n"
          + "  += MANAGE PEMBAYARAN =+\n\n");
        header.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
        header.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(header);

        // ---- Patient Info ----
        StringItem info = new StringItem(null,
            "  +----------------------+\n"
          + "  | Nama: " + nama + "\n"
          + "  | No. Antrian: " + noUrut + "\n"
          + "  +----------------------+\n\n");
        info.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_PLAIN, Font.SIZE_SMALL));
        info.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(info);

        // ---- Total Tagihan ----
        StringItem tagihan = new StringItem(null,
            "  +----------------------+\n"
          + "  | Total Tagihan:       |\n"
          + "  |  " + PembayaranService.formatRupiah(pembayaran.getTotalBiaya()) + "\n"
          + "  +----------------------+\n\n");
        tagihan.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
        tagihan.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(tagihan);

        // ---- Current Status ----
        String currentStatus = pembayaran.isStatusLunas() ? "Lunas" : "Belum Bayar";
        StringItem statusDisplay = new StringItem(null,
            "  Status: [" + currentStatus + "]\n\n");
        statusDisplay.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
        statusDisplay.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(statusDisplay);

        // ---- Options ----
        StringItem options = new StringItem(null,
            "  +----------------------+\n"
          + "  | 1. Belum Bayar       |\n"
          + "  +----------------------+\n"
          + "  +----------------------+\n"
          + "  | 2. Lunas             |\n"
          + "  +----------------------+\n"
          + "  +----------------------+\n"
          + "  | 3. Menunggu          |\n"
          + "  |    Verifikasi        |\n"
          + "  +----------------------+\n\n");
        options.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_PLAIN, Font.SIZE_SMALL));
        options.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(options);

        // ---- Commands ----
        cmdBelumBayar  = new Command("BelumBayar", Command.SCREEN, 1);
        cmdLunas       = new Command("Lunas", Command.SCREEN, 2);
        cmdVerifikasi  = new Command("Verifikasi", Command.SCREEN, 3);
        cmdKembali     = new Command("Kembali", Command.BACK, 4);
        addCommand(cmdBelumBayar);
        addCommand(cmdLunas);
        addCommand(cmdVerifikasi);
        addCommand(cmdKembali);
        setCommandListener(this);
    }

    public void commandAction(Command c, Displayable d) {
        if (c == cmdBelumBayar) {
            simpanStatus(false);
        } else if (c == cmdLunas) {
            simpanStatus(true);
        } else if (c == cmdVerifikasi) {
            // Mark as not yet lunas (menunggu verifikasi)
            simpanStatus(false);
        } else if (c == cmdKembali) {
            ScreenManager.show(new DetailPasienForm(antrian));
        }
    }

    private void simpanStatus(boolean lunas) {
        PembayaranService svc = new PembayaranService();
        svc.ubahStatus(pembayaran.getIdPembayaran(), lunas);

        String msg = lunas ? "Lunas" : "Belum Bayar";
        Alert alert = new Alert("Tersimpan",
            "Status pembayaran diubah\nmenjadi [" + msg + "]", null, AlertType.INFO);
        alert.setTimeout(2000);
        ScreenManager.showAlert(alert, new DaftarAntrianForm());
    }

    private String formatNoUrut(int no) {
        String num;
        if (no < 10)       num = "00" + no;
        else if (no < 100) num = "0" + no;
        else               num = String.valueOf(no);
        return "#" + num;
    }
}
