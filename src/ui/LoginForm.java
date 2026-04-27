package ui;

import javax.microedition.lcdui.*;
import service.LoginService;

/**
 * Login screen — matches Stitch design #4 and #11.
 * Clean login with clinic branding header, bordered text fields.
 */
public class LoginForm extends Form implements CommandListener {

    private TextField txtUser;
    private TextField txtPass;
    private Command cmdMasuk;
    private Command cmdKembali;

    public LoginForm() {
        super("Login");

        // ---- Clinic header ----
        StringItem logo = new StringItem(null,
            "\n"
          + "      _____\n"
          + "     |  +  |  Klinik\n"
          + "     |_____|  Sehat\n"
          + "              Sejahtera\n\n");
        logo.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_BOLD, Font.SIZE_SMALL));
        logo.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(logo);

        // ---- Separator ----
        append(new Spacer(getWidth(), 8));

        // ---- Username field ----
        StringItem lblUser = new StringItem(null, "  USERNAME\n");
        lblUser.setFont(Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_BOLD, Font.SIZE_SMALL));
        lblUser.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(lblUser);

        txtUser = new TextField(null, "", 32, TextField.ANY);
        txtUser.setLayout(Item.LAYOUT_EXPAND | Item.LAYOUT_NEWLINE_AFTER);
        append(txtUser);

        append(new Spacer(getWidth(), 6));

        // ---- Password field ----
        StringItem lblPass = new StringItem(null, "  PASSWORD\n");
        lblPass.setFont(Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_BOLD, Font.SIZE_SMALL));
        lblPass.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(lblPass);

        txtPass = new TextField(null, "", 32, TextField.PASSWORD);
        txtPass.setLayout(Item.LAYOUT_EXPAND | Item.LAYOUT_NEWLINE_AFTER);
        append(txtPass);

        append(new Spacer(getWidth(), 10));

        // ---- Login button visual ----
        StringItem btnLogin = new StringItem(null,
            " +------------------+\n"
          + " |      LOGIN       |\n"
          + " +------------------+\n");
        btnLogin.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
        btnLogin.setLayout(Item.LAYOUT_CENTER | Item.LAYOUT_NEWLINE_AFTER);
        append(btnLogin);

        append(new Spacer(getWidth(), 8));

        // ---- Hint ----
        StringItem hint = new StringItem(null,
            "  Admin  : kel5 / abcd\n"
          + "  Pasien : dosen / hijk\n");
        hint.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_PLAIN, Font.SIZE_SMALL));
        hint.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(hint);

        // ---- Commands ----
        cmdMasuk   = new Command("Login", Command.OK, 1);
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