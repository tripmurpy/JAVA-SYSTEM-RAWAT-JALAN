package ui;

import javax.microedition.lcdui.*;

/**
 * Patient menu — matches Stitch "Ambil Antrian" style design.
 * Clean bordered list items with numbered options.
 */
public class PasienMenuForm extends Form implements CommandListener {

    private Command cmdDaftar;
    private Command cmdCek;
    private Command cmdFarmasi;
    private Command cmdLogout;

    public PasienMenuForm() {
        super("Menu Pasien");

        // ---- Header ----
        StringItem header = new StringItem(null,
            "\n"
          + "  +------ MENU PASIEN ------+\n\n");
        header.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
        header.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(header);

        // ---- Menu Items ----
        StringItem menu1 = new StringItem(null,
            "  +------------------------+\n"
          + "  | 1. Ambil Antrian       |\n"
          + "  +------------------------+\n");
        menu1.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
        menu1.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(menu1);

        StringItem desc1 = new StringItem(null,
            "  Daftar antrian baru\n\n");
        desc1.setFont(Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_ITALIC, Font.SIZE_SMALL));
        desc1.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(desc1);

        StringItem menu2 = new StringItem(null,
            "  +------------------------+\n"
          + "  | 2. Cek Antrian         |\n"
          + "  +------------------------+\n");
        menu2.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
        menu2.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(menu2);

        StringItem desc2 = new StringItem(null,
            "  Lihat status antrian Anda\n\n");
        desc2.setFont(Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_ITALIC, Font.SIZE_SMALL));
        desc2.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(desc2);

        StringItem menu3 = new StringItem(null,
            "  +------------------------+\n"
          + "  | 3. Status Farmasi      |\n"
          + "  +------------------------+\n");
        menu3.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
        menu3.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(menu3);

        StringItem desc3 = new StringItem(null,
            "  Cek status obat Anda\n\n");
        desc3.setFont(Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_ITALIC, Font.SIZE_SMALL));
        desc3.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(desc3);

        // ---- Commands ----
        cmdDaftar  = new Command("Daftar", Command.SCREEN, 1);
        cmdCek     = new Command("Cek", Command.SCREEN, 2);
        cmdFarmasi = new Command("Farmasi", Command.SCREEN, 3);
        cmdLogout  = new Command("Logout", Command.BACK, 4);
        addCommand(cmdDaftar);
        addCommand(cmdCek);
        addCommand(cmdFarmasi);
        addCommand(cmdLogout);
        setCommandListener(this);
    }

    public void commandAction(Command c, Displayable d) {
        if (c == cmdDaftar) {
            ScreenManager.show(new PasienDaftarStep1());
        } else if (c == cmdCek) {
            ScreenManager.show(new PasienCekAntrianForm());
        } else if (c == cmdFarmasi) {
            ScreenManager.show(new StatusFarmasiForm());
        } else if (c == cmdLogout) {
            service.LoginService.logout();
            ScreenManager.show(new WelcomeForm());
        }
    }
}
