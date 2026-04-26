package ui;

import javax.microedition.lcdui.*;
import service.LoginService;

/**
 * Login screen — clean, minimal, Google/Apple-inspired.
 *
 * Satu form untuk semua role.
 * Role otomatis terdeteksi dari email yang dimasukkan.
 */
public class LoginForm extends Form implements CommandListener {

    private TextField txtEmail;
    private TextField txtPassword;
    private Command cmdMasuk;

    public LoginForm() {
        super("");

        // --- Branding header ---
        StringItem logo = new StringItem(null, "\n");
        append(logo);

        StringItem brand = new StringItem(null, "Klinik Sehat Sejahtera");
        brand.setFont(Font.getFont(
            Font.FACE_PROPORTIONAL, Font.STYLE_BOLD, Font.SIZE_LARGE));
        brand.setLayout(Item.LAYOUT_CENTER | Item.LAYOUT_NEWLINE_AFTER);
        append(brand);

        StringItem tagline = new StringItem(null, "Sistem Rawat Jalan");
        tagline.setFont(Font.getFont(
            Font.FACE_PROPORTIONAL, Font.STYLE_PLAIN, Font.SIZE_SMALL));
        tagline.setLayout(Item.LAYOUT_CENTER | Item.LAYOUT_NEWLINE_AFTER);
        append(tagline);

        // --- Spacer ---
        append(new Spacer(getWidth(), 12));

        // --- Sign-in label ---
        StringItem lblSignIn = new StringItem(null, "Masuk ke akun Anda");
        lblSignIn.setFont(Font.getFont(
            Font.FACE_PROPORTIONAL, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
        lblSignIn.setLayout(Item.LAYOUT_CENTER | Item.LAYOUT_NEWLINE_AFTER);
        append(lblSignIn);

        // --- Spacer ---
        append(new Spacer(getWidth(), 8));

        // --- Email field ---
        txtEmail = new TextField("Email", "", 64, TextField.EMAILADDR);
        txtEmail.setLayout(Item.LAYOUT_EXPAND);
        append(txtEmail);

        // --- Password field ---
        txtPassword = new TextField("Password", "", 32, TextField.PASSWORD);
        txtPassword.setLayout(Item.LAYOUT_EXPAND);
        append(txtPassword);

        // --- Spacer ---
        append(new Spacer(getWidth(), 8));

        // --- Hint ---
        StringItem hint = new StringItem(null,
                "Pasien: email@user.id\nAdmin: adminuser@12");
        hint.setFont(Font.getFont(
            Font.FACE_PROPORTIONAL, Font.STYLE_ITALIC, Font.SIZE_SMALL));
        hint.setLayout(Item.LAYOUT_CENTER | Item.LAYOUT_NEWLINE_AFTER);
        append(hint);

        // --- Command ---
        cmdMasuk = new Command("Masuk", Command.OK, 1);
        addCommand(cmdMasuk);
        setCommandListener(this);
    }

    public void commandAction(Command c, Displayable d) {
        if (c == cmdMasuk) {
            doLogin();
        }
    }

    private void doLogin() {
        String email = txtEmail.getString();
        String pass  = txtPassword.getString();

        // Validasi kosong
        if (email == null || email.trim().length() == 0) {
            showError("Masukkan email Anda.");
            return;
        }
        if (pass == null || pass.trim().length() == 0) {
            showError("Masukkan password Anda.");
            return;
        }

        // Cek kredensial
        boolean ok = LoginService.login(email, pass);

        if (!ok) {
            showError("Email atau password salah.");
            return;
        }

        // Sukses — arahkan berdasarkan role
        if (LoginService.isAdmin()) {
            ScreenManager.show(new AdminDashboardForm());
        } else {
            ScreenManager.show(new PasienMenuForm());
        }
    }

    /**
     * Tampilkan pesan error sebagai Alert.
     */
    private void showError(String msg) {
        Alert alert = new Alert("Gagal",
            msg, null, AlertType.ERROR);
        alert.setTimeout(3000);
        ScreenManager.showAlert(alert, this);
    }
}
