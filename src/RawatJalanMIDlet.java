import javax.microedition.midlet.*;
import ui.ScreenManager;
import ui.LoginForm;

public class RawatJalanMIDlet extends MIDlet {

    public RawatJalanMIDlet() {
        ScreenManager.init(this);
    }

    protected void startApp() throws MIDletStateChangeException {
        ScreenManager.show(new LoginForm());
    }

    protected void pauseApp() {
    }

    protected void destroyApp(boolean unconditional) throws MIDletStateChangeException {
    }
}
