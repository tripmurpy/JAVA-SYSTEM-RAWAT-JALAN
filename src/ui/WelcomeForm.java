package ui;

import javax.microedition.lcdui.*;

/**
 * Welcome/Splash screen — matches Stitch design #15.
 * Big clinic name with clean layout and dual-action commands.
 */
public class WelcomeForm extends Form implements CommandListener {

    private Command cmdMasuk;
    private Command cmdAdmin;

    public WelcomeForm() {
        super("Klinik Sehat Sejahtera");

        // ---- Logo area ----
        StringItem logo = new StringItem(null,
            "\n"
          + "      _____\n"
          + "     |  +  |\n"
          + "     |_____|  Klinik\n"
          + "              Sehat\n"
          + "              Sejahtera\n\n");
        logo.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_BOLD, Font.SIZE_SMALL));
        logo.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(logo);

        // ---- Big Title ----
        StringItem title = new StringItem(null,
            "  KLINIK SEHAT\n"
          + "  SEJAHTERA\n");
        title.setFont(Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_BOLD, Font.SIZE_LARGE));
        title.setLayout(Item.LAYOUT_CENTER | Item.LAYOUT_NEWLINE_AFTER);
        append(title);

        // ---- Subtitle ----
        StringItem subtitle = new StringItem(null,
            "  Sistem Rawat Jalan\n\n");
        subtitle.setFont(Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_PLAIN, Font.SIZE_MEDIUM));
        subtitle.setLayout(Item.LAYOUT_CENTER | Item.LAYOUT_NEWLINE_AFTER);
        append(subtitle);

        // ---- Separator ----
        append(new Spacer(getWidth(), 20));

        // ---- Action hint ----
        StringItem hint = new StringItem(null,
            " +------------------------+\n"
          + " |     MASUK / LOGIN      |\n"
          + " +------------------------+\n");
        hint.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
        hint.setLayout(Item.LAYOUT_CENTER | Item.LAYOUT_NEWLINE_AFTER);
        append(hint);

        append(new Spacer(getWidth(), 10));

        StringItem footer = new StringItem(null,
            "  Tekan 'Masuk' untuk login\n"
          + "  sebagai pasien.\n");
        footer.setFont(Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_ITALIC, Font.SIZE_SMALL));
        footer.setLayout(Item.LAYOUT_CENTER | Item.LAYOUT_NEWLINE_AFTER);
        append(footer);

        // ---- Commands ----
        cmdMasuk = new Command("Masuk", Command.OK, 1);
        cmdAdmin = new Command("Admin", Command.SCREEN, 2);
        addCommand(cmdMasuk);
        addCommand(cmdAdmin);
        setCommandListener(this);
    }

    public void commandAction(Command c, Displayable d) {
        if (c == cmdMasuk) {
            ScreenManager.show(new LoginForm());
        } else if (c == cmdAdmin) {
            ScreenManager.show(new LoginForm());
        }
    }
}