package ui;

import java.util.Vector;
import javax.microedition.lcdui.*;
import service.AntrianService;
import service.LoginService;
import model.Antrian;

/**
 * Dashboard utama — tampilkan ringkasan antrian hari ini
 * dan menu navigasi yang jelas.
 */
public class AdminDashboardForm extends Form implements CommandListener {

    private Command cmdTambah;
    private Command cmdDaftar;
    private Command cmdKeluar;

    public AdminDashboardForm() {
        super("Rawat Jalan");

        // --- Ticker running text ---
        setTicker(new Ticker("Sistem Rawat Jalan — Klinik Sehat Sejahtera"));

        // --- Header ringkasan ---
        AntrianService svc = new AntrianService();
        Vector semua = svc.ambilSemuaAntrian();

        int menunggu = 0;
        int diperiksa = 0;
        int selesai = 0;
        for (int i = 0; i < semua.size(); i++) {
            Antrian a = (Antrian) semua.elementAt(i);
            String s = a.getStatus();
            if ("Menunggu".equals(s))   menunggu++;
            if ("Diperiksa".equals(s))  diperiksa++;
            if ("Selesai".equals(s))    selesai++;
        }

        // Welcome — tampilkan email yang sedang login
        String user = LoginService.getCurrentUser();
        StringItem header = new StringItem(null,
            "Selamat Datang, Admin!\n" + (user != null ? user : "") + "\n");
        header.setFont(Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_BOLD, Font.SIZE_LARGE));
        append(header);

        // Separator
        append(new Spacer(getWidth(), 2));

        // Status counters
        StringItem lblStats = new StringItem("Antrian Hari Ini:", "");
        lblStats.setFont(Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
        append(lblStats);

        StringItem stats = new StringItem(null,
            "  >> Menunggu  : " + menunggu + "\n"
          + "  >> Diperiksa : " + diperiksa + "\n"
          + "  >> Selesai   : " + selesai + "\n"
          + "  >> Total     : " + semua.size() + "\n");
        stats.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_PLAIN, Font.SIZE_MEDIUM));
        append(stats);

        // Separator
        append(new Spacer(getWidth(), 4));

        // Info
        StringItem hint = new StringItem(null, "Pilih menu di bawah:");
        hint.setFont(Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_ITALIC, Font.SIZE_SMALL));
        append(hint);

        // --- Commands ---
        cmdTambah  = new Command("+ Tambah", Command.SCREEN, 1);
        cmdDaftar  = new Command("Daftar", Command.SCREEN, 2);
        cmdKeluar  = new Command("Keluar", Command.EXIT, 3);
        addCommand(cmdTambah);
        addCommand(cmdDaftar);
        addCommand(cmdKeluar);
        setCommandListener(this);
    }

    public void commandAction(Command c, Displayable d) {
        if (c == cmdTambah) {
            ScreenManager.show(new BuatAntrianForm());
        } else if (c == cmdDaftar) {
            ScreenManager.show(new DaftarAntrianForm());
        } else if (c == cmdKeluar) {
            LoginService.logout();
            ScreenManager.show(new LoginForm());
        }
    }
}
