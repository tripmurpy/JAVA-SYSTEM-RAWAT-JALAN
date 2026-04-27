import javax.microedition.midlet.*;
import javax.microedition.lcdui.Display;
import ui.canvas.UICanvas;
import ui.canvas.WelcomeScreen;
import ui.ScreenManager;

public class RawatJalanMIDlet extends MIDlet {
    private UICanvas canvas;

    public RawatJalanMIDlet() {
    }

    protected void startApp() throws MIDletStateChangeException {
        if (canvas == null) {
            ScreenManager.init(this);
            canvas = new UICanvas();
            canvas.showScreen(new WelcomeScreen());
            canvas.start();
        }
        Display.getDisplay(this).setCurrent(canvas);
    }

    protected void pauseApp() {
    }

    protected void destroyApp(boolean unconditional) throws MIDletStateChangeException {
        if (canvas != null) {
            canvas.stop();
        }
    }
}
