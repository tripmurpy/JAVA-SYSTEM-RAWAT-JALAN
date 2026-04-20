package ui;

import javax.microedition.lcdui.Display;
import javax.microedition.lcdui.Displayable;
import javax.microedition.midlet.MIDlet;

public class ScreenManager {
    private static MIDlet midlet;
    private static Display display;
    
    public static void init(MIDlet m) {
        midlet = m;
        display = Display.getDisplay(midlet);
    }
    
    public static void show(Displayable d) {
        display.setCurrent(d);
    }
    
    public static MIDlet getMidlet() {
        return midlet;
    }
}
