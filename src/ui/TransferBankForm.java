package ui;

import javax.microedition.lcdui.*;
import model.Pembayaran;
import model.Antrian;
import service.PembayaranService;

/**
 * Bank Transfer Details — matches Stitch design #2.
 * Shows bank account info for patient to transfer payment.
 */
public class TransferBankForm extends Form implements CommandListener {

    private Pembayaran pembayaran;
    private Antrian antrian;
    private Command cmdKonfirmasi;
    private Command cmdKembali;

    public TransferBankForm(Pembayaran pembayaran, Antrian antrian) {
        super("Transfer Bank");

        this.pembayaran = pembayaran;
        this.antrian = antrian;

        // ---- Header ----
        StringItem header = new StringItem(null,
            "\n"
          + "  +=  TRANSFER BANK  =+\n\n");
        header.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
        header.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(header);

        // ---- Amount ----
        StringItem amount = new StringItem(null,
            "  +--------------------+\n"
          + "  | Total:             |\n"
          + "  |  " + PembayaranService.formatRupiah(pembayaran.getTotalBiaya()) + "\n"
          + "  +--------------------+\n\n");
        amount.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
        amount.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(amount);

        // ---- Bank BCA ----
        StringItem bca = new StringItem(null,
            "  +--------------------+\n"
          + "  | Bank BCA           |\n"
          + "  | No. Rek:           |\n"
          + "  | 012-345-6789       |\n"
          + "  | a.n. Klinik Sehat  |\n"
          + "  |      Sejahtera     |\n"
          + "  +--------------------+\n\n");
        bca.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_PLAIN, Font.SIZE_SMALL));
        bca.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(bca);

        // ---- Bank BNI ----
        StringItem bni = new StringItem(null,
            "  +--------------------+\n"
          + "  | Bank BNI           |\n"
          + "  | No. Rek:           |\n"
          + "  | 098-765-4321       |\n"
          + "  | a.n. Klinik Sehat  |\n"
          + "  |      Sejahtera     |\n"
          + "  +--------------------+\n\n");
        bni.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_PLAIN, Font.SIZE_SMALL));
        bni.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(bni);

        // ---- Instructions ----
        StringItem instr = new StringItem(null,
            "  Setelah transfer,\n"
          + "  tekan 'Konfirmasi'\n"
          + "  untuk menyelesaikan\n"
          + "  pembayaran.\n");
        instr.setFont(Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_ITALIC, Font.SIZE_SMALL));
        instr.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(instr);

        // ---- Commands ----
        cmdKonfirmasi = new Command("Konfirmasi", Command.OK, 1);
        cmdKembali    = new Command("Kembali", Command.BACK, 2);
        addCommand(cmdKonfirmasi);
        addCommand(cmdKembali);
        setCommandListener(this);
    }

    public void commandAction(Command c, Displayable d) {
        if (c == cmdKonfirmasi) {
            PembayaranService svc = new PembayaranService();
            svc.bayar(pembayaran.getIdPembayaran(), "Transfer Bank");

            Alert alert = new Alert("Pembayaran Berhasil",
                "Transfer berhasil\ndikonfirmasi.\n\nTerima kasih!",
                null, AlertType.INFO);
            alert.setTimeout(3000);
            ScreenManager.showAlert(alert, new PasienMenuForm());
        } else if (c == cmdKembali) {
            ScreenManager.show(new PembayaranMethodForm(antrian));
        }
    }
}
