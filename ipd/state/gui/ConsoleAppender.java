//
package ipd.state.gui;
// ------------------------------
// Archivo: ConsoleAppender.java
// ------------------------------

import javax.swing.*;
import java.io.OutputStream;
import java.io.PrintStream;

/**
 * Redirige System.out y System.err a un JTextArea.
 * Permite además restaurar las salidas originales (detach).
 */
public class ConsoleAppender {
    private static PrintStream originalOut;
    private static PrintStream originalErr;
    private static PrintStream redirected;

    public static void attach(JTextArea area) {
        if (originalOut == null) {
            originalOut = System.out;
            originalErr = System.err;
        }
        redirected = new PrintStream(new TextAreaOutputStream(area));
        System.setOut(redirected);
        System.setErr(redirected);
    }

    public static void detach() {
        if (originalOut != null) {
            System.setOut(originalOut);
        }
        if (originalErr != null) {
            System.setErr(originalErr);
        }
    }

    private static class TextAreaOutputStream extends OutputStream {
        private final JTextArea area;

        public TextAreaOutputStream(JTextArea area) {
            this.area = area;
        }

        @Override
        public void write(int b) {
            SwingUtilities.invokeLater(() -> {
                area.append(String.valueOf((char) b));
                area.setCaretPosition(area.getDocument().getLength());
            });
        }

        @Override
        public void write(byte[] b, int off, int len) {
            final String s = new String(b, off, len);
            SwingUtilities.invokeLater(() -> {
                area.append(s);
                area.setCaretPosition(area.getDocument().getLength());
            });
        }
    }
}