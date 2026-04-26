package ui;

import java.util.Vector;
import javax.microedition.lcdui.*;
import model.Antrian;
import service.AntrianService;

/**
 * Daftar antrian hari ini.
 * Setiap item menampilkan: status icon, nomor urut, nama pasien, nama dokter.
 * Tap item → cycle status: Menunggu → Diperiksa → Selesai.
 */
public class DaftarAntrianForm extends List implements CommandListener {

    private Command cmdKembali;
    private Command cmdRefresh;
    private Vector daftarAntrian;
    private AntrianService antrianService;

    public DaftarAntrianForm() {
        super("Daftar Antrian", List.IMPLICIT);

        setTicker(new Ticker("Tap antrian untuk mengubah status"));

        antrianService = new AntrianService();

        cmdKembali  = new Command("Kembali", Command.BACK, 2);
        cmdRefresh  = new Command("Refresh", Command.SCREEN, 1);
        addCommand(cmdKembali);
        addCommand(cmdRefresh);
        setCommandListener(this);

        muatData();
    }

    private void muatData() {
        // Hapus semua item lama
        while (size() > 0) {
            delete(0);
        }

        daftarAntrian = antrianService.ambilSemuaAntrian();

        if (daftarAntrian.size() == 0) {
            append("-- Belum ada antrian --", null);
            return;
        }

        // Header counts
        int menunggu = 0, diperiksa = 0, selesai = 0;
        for (int i = 0; i < daftarAntrian.size(); i++) {
            Antrian a = (Antrian) daftarAntrian.elementAt(i);
            String s = a.getStatus();
            if ("Menunggu".equals(s))   menunggu++;
            if ("Diperiksa".equals(s))  diperiksa++;
            if ("Selesai".equals(s))    selesai++;
        }
        append("W:" + menunggu + " | P:" + diperiksa + " | S:" + selesai, null);
        append("----------------------------", null);

        for (int i = 0; i < daftarAntrian.size(); i++) {
            Antrian a = (Antrian) daftarAntrian.elementAt(i);

            String icon = getStatusIcon(a.getStatus());
            String line = icon + " #" + a.getNoUrut()
                + " " + a.getPasien().getNama()
                + " > " + a.getDokter().getNama();
            append(line, null);
        }
    }

    private String getStatusIcon(String status) {
        if ("Menunggu".equals(status))   return "[..]";
        if ("Diperiksa".equals(status))  return "[>>]";
        if ("Selesai".equals(status))    return "[OK]";
        return "[??]";
    }

    public void commandAction(Command c, Displayable d) {
        if (c == cmdRefresh) {
            muatData();
            return;
        }

        if (c == List.SELECT_COMMAND) {
            if (daftarAntrian == null || daftarAntrian.size() == 0) {
                return;
            }

            // Offset by 2 for the header rows
            int index = getSelectedIndex() - 2;
            if (index < 0 || index >= daftarAntrian.size()) {
                return; // user tapped header row
            }

            Antrian a = (Antrian) daftarAntrian.elementAt(index);
            String statusLama = a.getStatus();
            String statusBaru = getStatusBerikutnya(statusLama);

            if (statusBaru != null) {
                antrianService.ubahStatus(a.getIdAntrian(), statusBaru);

                Alert info = new Alert("Status Diperbarui");
                info.setString(
                    a.getPasien().getNama() + "\n\n"
                  + getStatusIcon(statusLama) + " " + statusLama
                  + "\n       ||\n"
                  + getStatusIcon(statusBaru) + " " + statusBaru);
                info.setType(AlertType.INFO);
                info.setTimeout(2000);

                muatData();
                ScreenManager.showAlert(info, this);
            } else {
                Alert info = new Alert("Sudah Selesai");
                info.setString(
                    a.getPasien().getNama()
                  + " sudah selesai diperiksa.\n\n"
                  + "Tidak ada perubahan status.");
                info.setType(AlertType.INFO);
                info.setTimeout(2000);
                ScreenManager.showAlert(info, this);
            }

        } else if (c == cmdKembali) {
            ScreenManager.show(new AdminDashboardForm());
        }
    }

    private String getStatusBerikutnya(String status) {
        if ("Menunggu".equals(status))   return "Diperiksa";
        if ("Diperiksa".equals(status))  return "Selesai";
        return null; // sudah Selesai
    }
}
