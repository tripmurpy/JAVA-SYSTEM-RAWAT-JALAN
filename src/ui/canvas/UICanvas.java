package ui.canvas;

import javax.microedition.lcdui.*;
import javax.microedition.lcdui.game.GameCanvas;

/**
 * Single GameCanvas that renders all screens pixel-perfectly.
 * Manages screen stack and delegates paint/input to active BaseScreen.
 */
public class UICanvas extends GameCanvas implements Runnable {

    private static UICanvas instance;
    private BaseScreen currentScreen;
    private boolean running = true;
    private Thread renderThread;

    public UICanvas() {
        super(false);  // suppress default key events
        setFullScreenMode(true);
        instance = this;
    }

    public static UICanvas getInstance() {
        return instance;
    }

    /**
     * Navigate to a new screen.
     */
    public void showScreen(BaseScreen screen) {
        this.currentScreen = screen;
        screen.setCanvas(this);
        screen.onShow();
        render();
    }

    /**
     * Get the active screen.
     */
    public BaseScreen getCurrentScreen() {
        return currentScreen;
    }

    /**
     * Start the render loop.
     */
    public void start() {
        running = true;
        renderThread = new Thread(this);
        renderThread.start();
    }

    /**
     * Stop the render loop.
     */
    public void stop() {
        running = false;
    }

    /**
     * Render current screen immediately.
     */
    public void render() {
        if (currentScreen == null) return;

        Graphics g = getGraphics();
        currentScreen.paint(g);
        flushGraphics();
    }

    /**
     * Background render loop (low framerate to save battery).
     */
    public void run() {
        while (running) {
            render();
            try {
                Thread.sleep(100);  // ~10fps, enough for UI
            } catch (InterruptedException e) {
                break;
            }
        }
    }

    /**
     * Handle key events.
     */
    protected void keyPressed(int keyCode) {
        if (currentScreen != null) {
            currentScreen.keyPressed(keyCode);
            render();
        }
    }

    protected void pointerPressed(int x, int y) {
        if (currentScreen != null) {
            currentScreen.pointerPressed(x, y);
            render();
        }
    }

    protected void pointerReleased(int x, int y) {
        if (currentScreen != null) {
            currentScreen.pointerReleased(x, y);
            render();
        }
    }

    /**
     * Canvas dimensions.
     */
    public int getCanvasWidth() {
        return getWidth();
    }

    public int getCanvasHeight() {
        return getHeight();
    }
}
