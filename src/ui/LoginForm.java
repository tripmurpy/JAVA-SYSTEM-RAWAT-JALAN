package ui;

import javax.microedition.lcdui.*;
import service.LoginService;

public class LoginForm extends Form implements CommandListener {

    private TextField txtUser;
    private TextField txtPass;
    private Command cmdMasuk;
    private Command cmdKembali;

    public LoginForm() {
        super("Masuk");

        setTicker(new Ticker("Masukkan username dan password Anda"));

        // Header
        StringItem header = new StringItem(null,
            "\nKlinik Sehat Sejahtera\n");
        header.setFont(Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_BOLD, Font.SIZE_LARGE));
        header.setLayout(Item.LAYOUT_CENTER | Item.LAYOUT_NEWLINE_AFTER);
        append(header);

        StringItem sub = new StringItem(null, "Sistem Rawat Jalan\n");
        sub.setFont(Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_PLAIN, Font.SIZE_SMALL));
        sub.setLayout(Item.LAYOUT_CENTER | Item.LAYOUT_NEWLINE_AFTER);
        append(sub);

        append(new Spacer(getWidth(), 8));

        // Fields
        txtUser = new TextField("Username", "", 32, TextField.ANY);
        txtUser.setLayout(Item.LAYOUT_EXPAND | Item.LAYOUT_NEWLINE_AFTER);
        append(txtUser);

        txtPass = new TextField("Password", "", 32, TextField.PASSWORD);
        txtPass.setLayout(Item.LAYOUT_EXPAND | Item.LAYOUT_NEWLINE_AFTER);
        append(txtPass);

        append(new Spacer(getWidth(), 6));

        // Hint
        StringItem hint = new StringItem(null,
            "Admin : kel5 / abcd\n" +
            "Pasien: dosen / hijk");
        hint.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_PLAIN, Font.SIZE_SMALL));
        hint.setLayout(Item.LAYOUT_CENTER | Item.LAYOUT_NEWLINE_AFTER);
        append(hint);

        // Commands
        cmdMasuk   = new Command("Masuk", Command.OK, 1);
        cmdKembali = new Command("Kembali", Command.BACK, 2);
        addCommand(cmdMasuk);
        addCommand(cmdKembali);
        setCommandListener(this);
    }

    public void commandAction(Command c, Displayable d) {
        if (c == cmdMasuk) {
            doLogin();
        } else if (c == cmdKembali) {
            ScreenManager.show(new WelcomeForm());
        }
    }

    private void doLogin() {
        String user = txtUser.getString().trim();
        String pass = txtPass.getString().trim();

        if (user.length() == 0 || pass.length() == 0) {
            tampilError("Username dan password\ntidak boleh kosong.");
            return;
        }

        if (!LoginService.login(user, pass)) {
            tampilError("Username atau password\nsalah. Coba lagi.");
            txtPass.setString("");
            return;
        }

        if (LoginService.isAdmin()) {
            ScreenManager.show(new AdminDashboardForm());
        } else {
            ScreenManager.show(new PasienMenuForm());
        }
    }

    private void tampilError(String pesan) {
        Alert alert = new Alert("Login Gagal", pesan, null, AlertType.ERROR);
        alert.setTimeout(3000);
        ScreenManager.showAlert(alert, this);
    }
}