package view;

import javax.swing.JPanel;
import javax.swing.Scrollable;
import javax.swing.BoxLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Rectangle;

/**
 * Wrapper scroll yang mengikuti lebar viewport tanpa mengunci tinggi konten.
 */
public class ResponsiveView extends JPanel implements Scrollable {
    public ResponsiveView(JPanel content) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setAlignmentX(Component.LEFT_ALIGNMENT);
        content.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        add(content);
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return new Dimension(400, 700);
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
        return 16;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
        return Math.max(visibleRect.height - 16, 16);
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return false;
    }
}
