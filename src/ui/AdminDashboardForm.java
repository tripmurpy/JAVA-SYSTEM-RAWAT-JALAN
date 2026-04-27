package ui;

import javax.microedition.lcdui.*;
import service.AntrianService;
import service.LoginService;
import java.util.Vector;
import model.Antrian;

/**
 * Admin Dashboard — expanded menu matching Stitch designs.
 * Shows summary stats + menu items for Monitor, Pembayaran, Farmasi.
 */
public class AdminDashboardForm extends Form implements CommandListener {

    private Command cmdMonitor;
    private Command cmdPembayaran;
    private Command cmdFarmasi;
    private Command cmdLogout;

    public AdminDashboardForm() {
        super("Admin Dashboard");

        // ---- Get stats ----
        AntrianService svc = new AntrianService();
        Vector semua = svc.ambilSemuaAntrian();
        int menunggu = 0, periksa = 0, selesai = 0;
        for (int i = 0; i < semua.size(); i++) {
            Antrian a = (Antrian) semua.elementAt(i);
            if ("Menunggu".equals(a.getStatus()))    menunggu++;
            else if ("Diperiksa".equals(a.getStatus())) periksa++;
            else if ("Selesai".equals(a.getStatus()))   selesai++;
        }

        // ---- Admin Header ----
        StringItem header = new StringItem(null,
            "\n"
          + "  +== ADMIN DASHBOARD ==+\n"
          + "  | Klinik Sehat        |\n"
          + "  | Sejahtera           |\n"
          + "  +---------------------+\n\n");
        header.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
        header.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(header);

        // ---- Stats Card ----
        StringItem stats = new StringItem(null,
            "  +----  STATISTIK  -----+\n"
          + "  | Menunggu  :  " + padNum(menunggu) + "       |\n"
          + "  | Diperiksa :  " + padNum(periksa) + "       |\n"
          + "  | Selesai   :  " + padNum(selesai) + "       |\n"
          + "  | Total     :  " + padNum(semua.size()) + "       |\n"
          + "  +---------------------+\n\n");
        stats.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_PLAIN, Font.SIZE_SMALL));
        stats.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(stats);

        // ---- Menu: Monitor Pasien ----
        StringItem menu1 = new StringItem(null,
            "  +---------------------+\n"
          + "  | 1. Monitor Pasien   |\n"
          + "  +---------------------+\n\n");
        menu1.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
        menu1.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(menu1);

        // ---- Menu: Manage Pembayaran ----
        StringItem menu2 = new StringItem(null,
            "  +---------------------+\n"
          + "  | 2. Kelola Bayar     |\n"
          + "  +---------------------+\n\n");
        menu2.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
        menu2.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(menu2);

        // ---- Menu: Antrean Resep ----
        StringItem menu3 = new StringItem(null,
            "  +---------------------+\n"
          + "  | 3. Antrean Resep    |\n"
          + "  +---------------------+\n\n");
        menu3.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
        menu3.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(menu3);

        // ---- Commands ----
        cmdMonitor    = new Command("Monitor", Command.SCREEN, 1);
        cmdPembayaran = new Command("Bayar", Command.SCREEN, 2);
        cmdFarmasi    = new Command("Resep", Command.SCREEN, 3);
        cmdLogout     = new Command("Logout", Command.BACK, 4);
        addCommand(cmdMonitor);
        addCommand(cmdPembayaran);
        addCommand(cmdFarmasi);
        addCommand(cmdLogout);
        setCommandListener(this);
    }

    public void commandAction(Command c, Displayable d) {
        if (c == cmdMonitor) {
            ScreenManager.show(new DaftarAntrianForm());
        } else if (c == cmdPembayaran) {
            ScreenManager.show(new ManagePembayaranListForm());
        } else if (c == cmdFarmasi) {
            ScreenManager.show(new AntreanResepForm());
        } else if (c == cmdLogout) {
            LoginService.logout();
            ScreenManager.show(new WelcomeForm());
        }
    }

    private String padNum(int n) {
        if (n < 10)  return " " + n;
        return String.valueOf(n);
    }
}
