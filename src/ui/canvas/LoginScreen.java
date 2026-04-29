package ui.canvas;

import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.game.GameCanvas;
import javax.microedition.lcdui.TextField;
import javax.microedition.lcdui.TextBox;
import javax.microedition.lcdui.Command;
import javax.microedition.lcdui.CommandListener;
import javax.microedition.lcdui.Displayable;
import javax.microedition.lcdui.Alert;
import javax.microedition.lcdui.AlertType;
import service.LoginService;
import ui.ScreenManager;

/**
 * Login screen — matches Stitch Patient Login design #4.
 * Shows clinic logo, username/PIN fields, and LOGIN button.
 * Uses TextBox for actual text input (J2ME constraint).
 */
public class LoginScreen extends BaseScreen {

    private boolean isAdmin;
    private String username = "";
    private String password = "";
    private int focusField = 0;  // 0=username, 1=password, 2=login button

    // We use a state to track if we're in a text input mode
    private boolean inputActive = false;

    public LoginScreen(boolean isAdmin) {
        this.isAdmin = isAdmin;
        itemCount = 3;  // username, password, login button
    }

    public String getTitle() {
        return isAdmin ? "Login Admin" : "Login Pasien";
    }

    public String getLeftCommand() { return "Back"; }
    public String getRightCommand() { return "Select"; }

    public void paint(Graphics g) {
        // Update dimensions
        this.width = canvas.getWidth();
        this.height = canvas.getHeight();

        int y = drawFrame(g);
        setContentClip(g);

        int cx = width / 2;
        int py = y + UITheme.PAD - scrollY;

        // ---- Clinic Logo (same as welcome) ----
        g.setColor(UITheme.COLOR_BORDER);
        int iconSize = 30;
        int iconX = cx - iconSize / 2;
        int iconY = py;
        // Cross
        g.fillRect(iconX + 10, iconY, 10, iconSize);
        g.fillRect(iconX, iconY + 10, iconSize, 10);
        g.drawRect(iconX - 3, iconY - 3, iconSize + 6, iconSize + 6);
        py += iconSize + 4;

        // Clinic name
        g.setFont(UITheme.FONT_SMALL_BOLD);
        g.setColor(UITheme.COLOR_TEXT);
        g.drawString("Klinik Sehat", cx, py, Graphics.TOP | Graphics.HCENTER);
        py += UITheme.FONT_SMALL_BOLD.getHeight();
        g.drawString("Sejahtera", cx, py, Graphics.TOP | Graphics.HCENTER);
        py += UITheme.FONT_SMALL_BOLD.getHeight() + UITheme.PAD_LARGE;

        // ---- Username field ----
        int fieldX = UITheme.PAD;
        int fieldW = width - UITheme.PAD * 2;

        // Label
        g.setFont(UITheme.FONT_BODY_BOLD);
        g.setColor(UITheme.COLOR_TEXT);
        g.drawString(isAdmin ? "Username" : "No. Rekam Medis",
            fieldX, py, Graphics.TOP | Graphics.LEFT);
        py += UITheme.FONT_BODY_BOLD.getHeight() + 4;

        // Input box
        int inputH = UITheme.FONT_BODY.getHeight() + 10;
        if (focusField == 0) {
            g.setColor(UITheme.COLOR_WHITE);
        } else {
            g.setColor(UITheme.COLOR_CARD_BG);
        }
        g.fillRect(fieldX, py, fieldW, inputH);
        g.setColor(UITheme.COLOR_BORDER);
        g.drawRect(fieldX, py, fieldW, inputH);

        g.setFont(UITheme.FONT_BODY);
        g.setColor(UITheme.COLOR_TEXT);
        String displayUser = username.length() > 0 ? username : "";
        g.drawString(displayUser, fieldX + 6, py + 5, Graphics.TOP | Graphics.LEFT);

        // Cursor blink for active field
        if (focusField == 0) {
            int curX = fieldX + 6 + UITheme.FONT_BODY.stringWidth(displayUser);
            g.drawLine(curX, py + 3, curX, py + inputH - 3);
        }

        py += inputH + UITheme.PAD;

        // ---- PIN/Password field ----
        g.setFont(UITheme.FONT_BODY_BOLD);
        g.setColor(UITheme.COLOR_TEXT);
        g.drawString("PIN", fieldX, py, Graphics.TOP | Graphics.LEFT);
        py += UITheme.FONT_BODY_BOLD.getHeight() + 4;

        if (focusField == 1) {
            g.setColor(UITheme.COLOR_WHITE);
        } else {
            g.setColor(UITheme.COLOR_CARD_BG);
        }
        g.fillRect(fieldX, py, fieldW, inputH);
        g.setColor(UITheme.COLOR_BORDER);
        g.drawRect(fieldX, py, fieldW, inputH);

        g.setFont(UITheme.FONT_BODY);
        g.setColor(UITheme.COLOR_TEXT);
        // Show dots for password
        String displayPass = "";
        for (int i = 0; i < password.length(); i++) {
            displayPass += "*";
        }
        g.drawString(displayPass, fieldX + 6, py + 5, Graphics.TOP | Graphics.LEFT);

        if (focusField == 1) {
            int curX = fieldX + 6 + UITheme.FONT_BODY.stringWidth(displayPass);
            g.drawLine(curX, py + 3, curX, py + inputH - 3);
        }

        py += inputH + UITheme.PAD_LARGE;

        // ---- LOGIN Button ----
        int btnW = UITheme.FONT_LARGE_BOLD.stringWidth("LOGIN") + 30;
        int btnH = UITheme.FONT_LARGE_BOLD.getHeight() + 14;
        int btnX = (width - btnW) / 2;

        if (focusField == 2) {
            g.setColor(UITheme.COLOR_SELECT);
            g.fillRect(btnX, py, btnW, btnH);
            g.setColor(UITheme.COLOR_WHITE);
        } else {
            g.setColor(UITheme.COLOR_CARD_BG);
            g.fillRect(btnX, py, btnW, btnH);
            g.setColor(UITheme.COLOR_BORDER);
            g.drawRect(btnX, py, btnW, btnH);
            g.setColor(UITheme.COLOR_TEXT);
        }
        g.setFont(UITheme.FONT_LARGE_BOLD);
        g.drawString("LOGIN", cx, py + 7, Graphics.TOP | Graphics.HCENTER);

        maxScrollY = Math.max(0, (py + btnH + UITheme.PAD + scrollY) - contentY - contentH);
        resetClip(g);
    }

    public void keyPressed(int keyCode) {
        int gameAction = 0;
        try {
            gameAction = canvas.getGameAction(keyCode);
        } catch (Exception e) {}

        if (gameAction == GameCanvas.UP || keyCode == -1 || keyCode == '2') {
            if (focusField > 0) focusField--;
        } else if (gameAction == GameCanvas.DOWN || keyCode == -2 || keyCode == '8') {
            if (focusField < 2) focusField++;
        } else if (keyCode == -6) { // left soft key = Back
            canvas.showScreen(new WelcomeScreen());
        } else if (gameAction == GameCanvas.FIRE || keyCode == -5 || keyCode == 10 || keyCode == 13 || keyCode == '5') {
            handleAction();
        } else if (keyCode == -7) { // right soft key = Select
            handleAction();
        }
        canvas.render();
    }

    public void pointerPressed(int x, int y) {
        updateDimensions();
        
        // Soft key areas
        if (isSoftKeyHit(x, y)) {
            if (x < width / 2) {
                canvas.showScreen(new WelcomeScreen()); // Back
            } else {
                handleAction(); // Select
            }
            return;
        }

        // We use a relative py starting from content area
        int startY = UITheme.TITLE_HEIGHT + UITheme.PAD - scrollY;
        int py = startY;
        
        // Skip icon and clinic name area (approx 100px total)
        py += 30 + 4; // icon
        py += UITheme.FONT_SMALL_BOLD.getHeight() * 2 + UITheme.PAD_LARGE; // name

        int fieldW = width - UITheme.PAD * 2;
        int inputH = 50; // VERY tall hitbox for fields

        // Username field
        int userLabelH = UITheme.FONT_BODY_BOLD.getHeight() + 4;
        if (y >= py && y <= py + userLabelH + inputH) {
            focusField = 0;
            openTextInput(isAdmin ? "Username" : "No. Rekam Medis", username, false);
            return;
        }
        py += userLabelH + inputH + UITheme.PAD;

        // Password field
        int passLabelH = UITheme.FONT_BODY_BOLD.getHeight() + 4;
        if (y >= py && y <= py + passLabelH + inputH) {
            focusField = 1;
            openTextInput("PIN", password, true);
            return;
        }
        py += passLabelH + inputH + UITheme.PAD_LARGE;

        // Login button (Bigger hitbox)
        int btnW = 150; 
        int btnH = 60;
        int btnX = (width - btnW) / 2;
        // Accept clicks in a wide horizontal band for the button
        if (y >= py - 10 && y <= py + btnH + 20) {
            focusField = 2;
            doLogin();
            return;
        }
    }

    private void handleAction() {
        if (focusField == 0) {
            openTextInput("Username", username, false);
        } else if (focusField == 1) {
            openTextInput("PIN", password, true);
        } else if (focusField == 2) {
            doLogin();
        }
    }

    /**
     * Open a TextBox for actual text input (J2ME requires this).
     */
    private void openTextInput(String label, String current, final boolean isPassword) {
        int constraints = isPassword ? TextField.PASSWORD : TextField.ANY;
        final TextBox tb = new TextBox(label, current, 50, constraints);
        final Command cmdOk = new Command("OK", Command.OK, 1);
        final Command cmdCancel = new Command("Batal", Command.CANCEL, 2);
        tb.addCommand(cmdOk);
        tb.addCommand(cmdCancel);

        final LoginScreen self = this;
        tb.setCommandListener(new CommandListener() {
            public void commandAction(Command c, Displayable d) {
                if (c == cmdOk) {
                    String val = tb.getString();
                    if (isPassword) {
                        self.password = val != null ? val : "";
                    } else {
                        self.username = val != null ? val : "";
                    }
                }
                // Return to canvas
                ScreenManager.show(canvas);
            }
        });

        ScreenManager.show(tb);
    }

    /**
     * Attempt login with entered credentials.
     */
    private void doLogin() {
        if (username.length() == 0 || password.length() == 0) {
            showAlert("Error", "Masukkan username\ndan password!");
            return;
        }

        boolean ok = LoginService.login(username, password);
        if (!ok) {
            showAlert("Gagal", "Username atau password\nsalah. Coba lagi.");
            return;
        }

        // Route based on role
        if (LoginService.isAdmin()) {
            canvas.showScreen(new AdminDashScreen());
        } else {
            canvas.showScreen(new PatientMenuScreen());
        }
    }

    private void showAlert(String title, String msg) {
        Alert alert = new Alert(title, msg, null, AlertType.ERROR);
        alert.setTimeout(3000);
        ScreenManager.showAlert(alert, canvas);
    }
}
