package ui;

import javax.microedition.lcdui.*;

public class WelcomeForm extends Form implements CommandListener {

    private Command cmdLanjut;

    public WelcomeForm() {
        super("Klinik Sehat Sejahtera");

        setTicker(new Ticker("Selamat Datang di Sistem Rawat Jalan Klinik Sehat Sejahtera"));

        // Logo area
        StringItem logo = new StringItem(null,
            "\n" +
            "   [ + ]\n\n");
        logo.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_BOLD, Font.SIZE_LARGE));
        logo.setLayout(Item.LAYOUT_CENTER | Item.LAYOUT_NEWLINE_AFTER);
        append(logo);

        StringItem nama = new StringItem(null, "KLINIK SEHAT\nSEJAHTERA\n");
        nama.setFont(Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_BOLD, Font.SIZE_LARGE));
        nama.setLayout(Item.LAYOUT_CENTER | Item.LAYOUT_NEWLINE_AFTER);
        append(nama);

        StringItem tagline = new StringItem(null, "Sistem Rawat Jalan\n");
        tagline.setFont(Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_PLAIN, Font.SIZE_SMALL));
        tagline.setLayout(Item.LAYOUT_CENTER | Item.LAYOUT_NEWLINE_AFTER);
        append(tagline);

        append(new Spacer(getWidth(), 10));

        StringItem hint = new StringItem(null, "Pilih peran Anda untuk masuk.");
        hint.setFont(Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_ITALIC, Font.SIZE_SMALL));
        hint.setLayout(Item.LAYOUT_CENTER | Item.LAYOUT_NEWLINE_AFTER);
        append(hint);

        cmdLanjut = new Command("Lanjut", Command.OK, 1);
        addCommand(cmdLanjut);
        setCommandListener(this);
    }

    public void commandAction(Command c, Displayable d) {
        if (c == cmdLanjut) {
            ScreenManager.show(new LoginForm());
        }
    }
}