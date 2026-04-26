package ui;

import javax.microedition.lcdui.*;
import service.LoginService;

/**
 * Patient menu — simple, 2 choices only.
 * "Daftar Antrian" and "Cek Antrian Saya".
 */
public class PasienMenuForm extends List implements CommandListener {

    private Command cmdKembali;

    public PasienMenuForm() {
        super("Menu Pasien", List.IMPLICIT);

        setTicker(new Ticker("Klinik Sehat Sejahtera"));

        append("Daftar Antrian", null);
        append("Cek Antrian Saya", null);

        cmdKembali = new Command("Logout", Command.BACK, 1);
        addCommand(cmdKembali);
        setCommandListener(this);
    }

    public void commandAction(Command c, Displayable d) {
        if (c == List.SELECT_COMMAND) {
            int idx = getSelectedIndex();
            if (idx == 0) {
                ScreenManager.show(new PasienDaftarStep1());
            } else if (idx == 1) {
                ScreenManager.show(new PasienCekAntrianForm());
            }
        } else if (c == cmdKembali) {
            LoginService.logout();
            ScreenManager.show(new LoginForm());
        }
    }
}

