package ui;

import javax.microedition.lcdui.*;
import model.Antrian;
import model.Pembayaran;
import service.PembayaranService;

/**
 * Payment Method Selection — matches Stitch design #1.
 * Patient chooses between Transfer Bank, Kartu Kredit, or Bayar di Kasir.
 */
public class PembayaranMethodForm extends Form implements CommandListener {

    private Antrian antrian;
    private Pembayaran pembayaran;
    private Command cmdTransfer;
    private Command cmdKasir;
    private Command cmdKembali;

    public PembayaranMethodForm(Antrian antrian) {
        super("Metode Pembayaran");

        this.antrian = antrian;

        PembayaranService svc = new PembayaranService();
        this.pembayaran = svc.ambilByAntrianId(antrian.getIdAntrian());

        double biaya = pembayaran != null ? pembayaran.getTotalBiaya() : 150000;

        // ---- Header ----
        StringItem header = new StringItem(null,
            "\n"
          + "  += METODE PEMBAYARAN =+\n\n");
        header.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
        header.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(header);

        // ---- Total ----
        StringItem total = new StringItem(null,
            "  +----------------------+\n"
          + "  | Total Tagihan:       |\n"
          + "  |                      |\n"
          + "  |  " + PembayaranService.formatRupiah(biaya) + "\n"
          + "  +----------------------+\n\n");
        total.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
        total.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(total);

        // ---- Methods ----
        StringItem method1 = new StringItem(null,
            "  +----------------------+\n"
          + "  | 1. Transfer Bank     |\n"
          + "  |    BCA / BNI / BRI   |\n"
          + "  +----------------------+\n\n");
        method1.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_PLAIN, Font.SIZE_SMALL));
        method1.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(method1);

        StringItem method2 = new StringItem(null,
            "  +----------------------+\n"
          + "  | 2. Bayar di Kasir    |\n"
          + "  |    Tunai / EDC       |\n"
          + "  +----------------------+\n\n");
        method2.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_PLAIN, Font.SIZE_SMALL));
        method2.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(method2);

        // ---- Hint ----
        StringItem hint = new StringItem(null,
            "  Pilih metode pembayaran\n"
          + "  menggunakan command.\n");
        hint.setFont(Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_ITALIC, Font.SIZE_SMALL));
        hint.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(hint);

        // ---- Commands ----
        cmdTransfer = new Command("Transfer", Command.SCREEN, 1);
        cmdKasir    = new Command("Kasir", Command.SCREEN, 2);
        cmdKembali  = new Command("Kembali", Command.BACK, 3);
        addCommand(cmdTransfer);
        addCommand(cmdKasir);
        addCommand(cmdKembali);
        setCommandListener(this);
    }

    public void commandAction(Command c, Displayable d) {
        if (c == cmdTransfer) {
            if (pembayaran != null) {
                ScreenManager.show(new TransferBankForm(pembayaran, antrian));
            }
        } else if (c == cmdKasir) {
            if (pembayaran != null) {
                // Mark as lunas via kasir
                PembayaranService svc = new PembayaranService();
                svc.bayar(pembayaran.getIdPembayaran(), "Kasir");

                Alert alert = new Alert("Pembayaran Kasir",
                    "Silakan menuju kasir\n"
                  + "untuk melakukan\n"
                  + "pembayaran.\n\n"
                  + "Kode: " + pembayaran.getIdPembayaran().substring(pembayaran.getIdPembayaran().length() - 6),
                    null, AlertType.INFO);
                alert.setTimeout(Alert.FOREVER);
                ScreenManager.showAlert(alert, new PasienMenuForm());
            }
        } else if (c == cmdKembali) {
            ScreenManager.show(new PasienMenuForm());
        }
    }
}
