package simon;

import javax.swing.SwingUtilities;

/**
 * Entry point for the desktop (Swing) Simon app.
 */
public final class Main {

    private Main() {
        // no instances
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SimonSwingApp::new);
    }
}
