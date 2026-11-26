package view.util;

import java.awt.Color;

/**
 * Adaptasi warna poster dari format data ke komponen Swing.
 */
public final class ColorUtil {
    private static final Color DEFAULT_POSTER = new Color(59, 74, 107);

    private ColorUtil() {
    }

    public static Color fromHex(String value) {
        try {
            return Color.decode(value);
        } catch (RuntimeException exception) {
            return DEFAULT_POSTER;
        }
    }
}
