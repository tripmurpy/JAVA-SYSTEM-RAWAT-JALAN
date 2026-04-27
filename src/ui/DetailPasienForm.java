package ui;

import javax.microedition.lcdui.*;
import model.Antrian;
import model.Pembayaran;
import service.AntrianService;
import service.PembayaranService;

/**
 * Detail Pasien — matches Stitch designs #12/#13.
 * Full patient detail card with status actions and payment/farmasi controls.
 */
public class DetailPasienForm extends Form implements CommandListener {

    private Antrian antrian;
    private Command cmdUbahMenunggu;
    private Command cmdUbahPeriksa;
    private Command cmdUbahSelesai;
    private Command cmdKelolaBayar;
    private Command cmdKembali;

    public DetailPasienForm(Antrian antrian) {
        super("Detail Pasien");

        this.antrian = antrian;

        String nama = antrian.getPasien() != null && antrian.getPasien().getNama() != null
                      ? antrian.getPasien().getNama() : "-";
        String noUrut = formatNoUrut(antrian.getNoUrut());
        String status = antrian.getStatus() != null ? antrian.getStatus() : "-";
        String dokter = antrian.getDokter() != null && antrian.getDokter().getNama() != null
                        ? antrian.getDokter().getNama() : "-";
        String poli = antrian.getDokter() != null && antrian.getDokter().getSpesialisasi() != null
                      ? antrian.getDokter().getSpesialisasi() : "-";

        // ---- Header ----
        StringItem header = new StringItem(null,
            "\n"
          + "  +=== DETAIL PASIEN ===+\n\n");
        header.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
        header.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(header);

        // ---- Patient Detail Card ----
        StringItem detail = new StringItem(null,
            "  +----------------------+\n"
          + "  | Nama:                |\n"
          + "  |  " + nama + "\n"
          + "  |                      |\n"
          + "  | No. Antrian:         |\n"
          + "  |  " + noUrut + "\n"
          + "  |                      |\n"
          + "  | Status:              |\n"
          + "  |  [" + status + "]\n"
          + "  |                      |\n"
          + "  | Dokter:              |\n"
          + "  |  " + dokter + "\n"
          + "  |                      |\n"
          + "  | Poli:                |\n"
          + "  |  " + poli + "\n"
          + "  +----------------------+\n\n");
        detail.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_PLAIN, Font.SIZE_SMALL));
        detail.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(detail);

        // ---- Payment Status ----
        PembayaranService pembSvc = new PembayaranService();
        Pembayaran pembayaran = pembSvc.ambilByAntrianId(antrian.getIdAntrian());

        String bayarStatus = "Belum Bayar";
        String bayarBiaya = "-";
        if (pembayaran != null) {
            bayarStatus = pembayaran.isStatusLunas() ? "Lunas" : "Belum Bayar";
            bayarBiaya = PembayaranService.formatRupiah(pembayaran.getTotalBiaya());
        }

        StringItem payCard = new StringItem(null,
            "  +--- PEMBAYARAN ------+\n"
          + "  | Biaya  : " + bayarBiaya + "\n"
          + "  | Status : [" + bayarStatus + "]\n"
          + "  +----------------------+\n\n");
        payCard.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_PLAIN, Font.SIZE_SMALL));
        payCard.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(payCard);

        // ---- Farmasi ----
        StringItem farmasi = new StringItem(null,
            "  +--- FARMASI ---------+\n"
          + "  | Resep  : -           |\n"
          + "  | Status : [Menunggu]  |\n"
          + "  +----------------------+\n\n");
        farmasi.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_PLAIN, Font.SIZE_SMALL));
        farmasi.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(farmasi);

        // ---- Actions hint ----
        StringItem hint = new StringItem(null,
            "  UBAH STATUS:\n"
          + "  Gunakan command untuk\n"
          + "  mengubah status pasien.\n");
        hint.setFont(Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_ITALIC, Font.SIZE_SMALL));
        hint.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(hint);

        // ---- Commands ----
        cmdUbahMenunggu = new Command("Menunggu", Command.SCREEN, 1);
        cmdUbahPeriksa  = new Command("Periksa", Command.SCREEN, 2);
        cmdUbahSelesai  = new Command("Selesai", Command.SCREEN, 3);
        cmdKelolaBayar  = new Command("Kelola", Command.SCREEN, 4);
        cmdKembali      = new Command("Kembali", Command.BACK, 5);

        addCommand(cmdUbahMenunggu);
        addCommand(cmdUbahPeriksa);
        addCommand(cmdUbahSelesai);
        addCommand(cmdKelolaBayar);
        addCommand(cmdKembali);
        setCommandListener(this);
    }

    public void commandAction(Command c, Displayable d) {
        if (c == cmdUbahMenunggu) {
            ubahStatus("Menunggu");
        } else if (c == cmdUbahPeriksa) {
            ubahStatus("Diperiksa");
        } else if (c == cmdUbahSelesai) {
            ubahStatus("Selesai");
        } else if (c == cmdKelolaBayar) {
            PembayaranService pembSvc = new PembayaranService();
            Pembayaran p = pembSvc.ambilByAntrianId(antrian.getIdAntrian());
            if (p != null) {
                ScreenManager.show(new ManagePembayaranForm(p, antrian));
            } else {
                Alert alert = new Alert("Info",
                    "Belum ada data\npembayaran untuk\npasien ini.", null, AlertType.INFO);
                alert.setTimeout(3000);
                ScreenManager.showAlert(alert, this);
            }
        } else if (c == cmdKembali) {
            ScreenManager.show(new DaftarAntrianForm());
        }
    }

    private void ubahStatus(String statusBaru) {
        AntrianService svc = new AntrianService();
        svc.ubahStatus(antrian.getIdAntrian(), statusBaru);

        Alert alert = new Alert("Berhasil",
            "Status diubah menjadi\n[" + statusBaru + "]", null, AlertType.INFO);
        alert.setTimeout(2000);

        // Reload
        antrian.setStatus(statusBaru);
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
