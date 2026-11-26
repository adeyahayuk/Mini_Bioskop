package view;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import java.awt.Component;
import java.awt.Dimension;

/**
 * Template dasar yang menyeragamkan kerangka layar aplikasi.
 */
public abstract class BaseView extends JPanel {
    protected final ViewNavigator navigator;

    protected BaseView(ViewNavigator navigator) {
        this.navigator = navigator;
        setLayout(new javax.swing.BoxLayout(this, javax.swing.BoxLayout.Y_AXIS));
        setBackground(UIComponents.COLOR_BG);
        setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    protected abstract String getTitle();

    protected abstract void buildContent(JPanel content);

    protected Runnable getBackAction() {
        return null;
    }

    // Panggil dari constructor subclass setelah field yang dibutuhkan buildContent terisi.
    protected final void init() {
        JPanel header = UIComponents.createHeader(getTitle(), getBackAction());
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(header);
        JPanel content = createContentPanel();
        buildContent(content);
        add(content);
    }

    private JPanel createContentPanel() {
        JPanel content = new JPanel();
        content.setLayout(new javax.swing.BoxLayout(content, javax.swing.BoxLayout.Y_AXIS));
        content.setBackground(UIComponents.COLOR_BG);
        content.setBorder(BorderFactory.createEmptyBorder(4, 16, 20, 16));
        content.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        return content;
    }
}
