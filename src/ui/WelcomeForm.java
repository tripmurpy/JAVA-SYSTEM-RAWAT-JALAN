package ui;

import javax.microedition.lcdui.*;

/**
 * Welcome screen — role selection.
 * Clean, only 2 options. Apple-like simplicity.
 */
public class WelcomeForm extends List implements CommandListener {

    public WelcomeForm() {
        super("Klinik Sehat Sejahtera", List.IMPLICIT);

        setTicker(new Ticker("Selamat Datang di Sistem Rawat Jalan"));

        append("Saya Pasien", null);
        append("Saya Staff", null);

        setCommandListener(this);
    }

    public void commandAction(Command c, Displayable d) {
        if (c == List.SELECT_COMMAND) {
            int idx = getSelectedIndex();
            if (idx == 0) {
                ScreenManager.show(new PasienMenuForm());
            } else if (idx == 1) {
                ScreenManager.show(new AdminDashboardForm());
            }
        }
    }
}
