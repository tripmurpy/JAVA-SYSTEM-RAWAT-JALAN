package ui.canvas;

import javax.microedition.lcdui.Graphics;

/**
 * Abstract base for all pixel-rendered screens.
 * Each screen defines its own paint and input handling.
 */
public abstract class BaseScreen {

    protected UICanvas canvas;
    protected int width = 240;  // Default sane dimensions
    protected int height = 320;
    protected int contentY;     // y offset below title bar
    protected int contentH;     // available height between title and command bar
    protected int scrollY = 0;  // vertical scroll offset
    protected int maxScrollY = 0;
    protected int selectedIndex = 0;  // for list screens
    protected int itemCount = 0;

    public void setCanvas(UICanvas canvas) {
        this.canvas = canvas;
        this.width = canvas.getWidth();
        this.height = canvas.getHeight();
        this.contentY = UITheme.TITLE_HEIGHT;
        this.contentH = height - UITheme.TITLE_HEIGHT - UITheme.CMD_HEIGHT;
    }

    /**
     * Render this screen. Called by UICanvas.
     */
    public abstract void paint(Graphics g);

    /**
     * Handle key press.
     */
    public abstract void keyPressed(int keyCode);

    /**
     * Handle touch/pointer press.
     */
    public void pointerPressed(int x, int y) {}

    /**
     * Handle touch/pointer release.
     */
    public void pointerReleased(int x, int y) {}

    /**
     * Get title for the title bar.
     */
    public abstract String getTitle();

    /**
     * Get left soft-key label.
     */
    public String getLeftCommand() { return null; }

    /**
     * Get right soft-key label.
     */
    public String getRightCommand() { return "Kembali"; }

    /**
     * Called when screen becomes active.
     */
    public void onShow() {
        scrollY = 0;
        selectedIndex = 0;
        updateDimensions(); // Force update on show
    }

    /**
     * Update width/height from canvas safely.
     */
    protected void updateDimensions() {
        if (canvas != null) {
            int w = canvas.getWidth();
            int h = canvas.getHeight();
            if (w > 0) this.width = w;
            if (h > 0) this.height = h;
            this.contentY = UITheme.TITLE_HEIGHT;
            this.contentH = height - UITheme.TITLE_HEIGHT - UITheme.CMD_HEIGHT;
        }
    }

    /**
     * Check if a pointer click hit the soft key area.
     * Uses a very generous area at the bottom of the screen.
     */
    protected boolean isSoftKeyHit(int x, int y) {
        updateDimensions(); 
        // Generous hitbox for the entire bottom command bar area
        // CMD_HEIGHT is 24, we add 20px margin above it
        return y >= (height - UITheme.CMD_HEIGHT - 20);
    }

    /**
     * Handle scroll up/down for content that exceeds screen.
     */
    protected void scrollUp() {
        scrollY = Math.max(0, scrollY - 30);
    }

    protected void scrollDown() {
        scrollY = Math.min(maxScrollY, scrollY + 30);
    }

    /**
     * Move selection up in list.
     */
    protected void selectUp() {
        if (selectedIndex > 0) {
            selectedIndex--;
        }
    }

    /**
     * Move selection down in list.
     */
    protected void selectDown() {
        if (selectedIndex < itemCount - 1) {
            selectedIndex++;
        }
    }

    /**
     * Draw the standard frame: background, title bar, command bar.
     * Returns the starting Y for content.
     */
    protected int drawFrame(Graphics g) {
        UITheme.fillBackground(g, width, height);
        UITheme.drawTitleBar(g, width, getTitle());
        UITheme.drawCommandBar(g, width, height,
            getLeftCommand(), getRightCommand());
        return contentY;
    }

    /**
     * Set clip to content area only (between title and command bar).
     */
    protected void setContentClip(Graphics g) {
        g.setClip(0, contentY, width, contentH);
    }

    /**
     * Reset clip to full screen.
     */
    protected void resetClip(Graphics g) {
        g.setClip(0, 0, width, height);
    }
}
