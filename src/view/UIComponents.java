package view;

import model.Movie;
import model.Schedule;
import view.util.ColorUtil;
import view.util.ScheduleFormatter;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

/** Kumpulan warna, tipografi, dan pembuat komponen Swing yang dipakai lintas layar. */
public class UIComponents {

    // Palet dan tipografi terpusat menjaga tampilan konsisten di seluruh alur.
    // ─── Color Palette ───────────────────────────────────────────────────────
    public static final Color COLOR_BG        = Color.WHITE;
    public static final Color COLOR_APP_BG    = new Color(247, 248, 250);
    public static final Color COLOR_CARD_BG   = Color.WHITE;
    public static final Color COLOR_CARD_GRAY = new Color(237, 238, 242);
    public static final Color COLOR_TEXT_MAIN = new Color(22, 22, 25);
    public static final Color COLOR_TEXT_MUTED= new Color(110, 110, 120);
    public static final Color COLOR_BORDER    = new Color(224, 226, 232);
    public static final Color COLOR_DARK_BTN  = new Color(22, 22, 25);
    public static final Color COLOR_SEAT_AVAILABLE = new Color(228, 230, 235);
    public static final Color COLOR_SEAT_RESERVED  = new Color(155, 162, 175);
    public static final Color COLOR_SEAT_SELECTED  = new Color(22, 22, 25);
    public static final Color COLOR_SUCCESS   = new Color(21, 160, 70);
    public static final Color COLOR_DANGER    = new Color(218, 36, 36);

    // ─── Fonts ───────────────────────────────────────────────────────────────
    public static final Font FONT_TITLE    = new Font("Segoe UI", Font.BOLD, 17);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BOLD_MD  = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FONT_BODY     = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_SMALL    = new Font("Segoe UI", Font.PLAIN, 11);

    // ─── Header Bar ──────────────────────────────────────────────────────────
    public static JPanel createHeader(String titleText, Runnable onBack) {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(COLOR_BG);
        header.setPreferredSize(new Dimension(320, 50));
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        header.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));

        // Vector arrow back button
        JButton btnBack = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                if (getModel().isRollover()) {
                    g2.setColor(new Color(240, 241, 245));
                    g2.fillOval(2, 2, w - 4, h - 4);
                }
                g2.setColor(COLOR_TEXT_MAIN);
                g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int cx = w / 2, cy = h / 2;
                g2.drawLine(cx + 7, cy, cx - 6, cy);
                g2.drawLine(cx - 6, cy, cx, cy - 6);
                g2.drawLine(cx - 6, cy, cx, cy + 6);
                g2.dispose();
            }
        };
        btnBack.setPreferredSize(new Dimension(36, 36));
        btnBack.setFocusPainted(false); btnBack.setBorderPainted(false);
        btnBack.setContentAreaFilled(false); btnBack.setCursor(new Cursor(Cursor.HAND_CURSOR));
        // Tombol kembali hanya ditampilkan bila layar menyediakan aksi navigasi.
        if (onBack != null) { btnBack.addActionListener(e -> onBack.run()); btnBack.setVisible(true); }
        else { btnBack.setVisible(false); }

        JLabel lblTitle = new JLabel(titleText, SwingConstants.CENTER);
        lblTitle.setFont(FONT_TITLE);
        lblTitle.setForeground(COLOR_TEXT_MAIN);

        JPanel rightSpacer = new JPanel();
        rightSpacer.setOpaque(false);
        rightSpacer.setPreferredSize(new Dimension(36, 36));

        header.add(btnBack,   BorderLayout.WEST);
        header.add(lblTitle,  BorderLayout.CENTER);
        header.add(rightSpacer, BorderLayout.EAST);
        return header;
    }

    // ─── Schedule Card ───────────────────────────────────────────────────────
    public static JPanel createScheduleCard(Movie movie, Schedule schedule) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(COLOR_CARD_GRAY);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 112));
        card.setPreferredSize(new Dimension(300, 112));
        card.setMinimumSize(new Dimension(0, 104));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSchedule = new JLabel("Detail Film");
        lblSchedule.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblSchedule.setForeground(COLOR_TEXT_MAIN);
        lblSchedule.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblMovie = new JLabel((movie != null) ? movie.getTitle() : "Nama Film");
        lblMovie.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblMovie.setForeground(COLOR_TEXT_MUTED);
        lblMovie.setAlignmentX(Component.LEFT_ALIGNMENT);

        String dateStr = (schedule != null) ? ScheduleFormatter.date(schedule) : "Tanggal";
        String timeStr = (schedule != null) ? ScheduleFormatter.time(schedule) : "10:00";

        JLabel lblDate = new JLabel("Tanggal: " + dateStr);
        lblDate.setFont(FONT_SMALL); lblDate.setForeground(COLOR_TEXT_MUTED);
        lblDate.setHorizontalAlignment(SwingConstants.LEFT);
        lblDate.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lblTime = new JLabel("Jam: " + timeStr);
        lblTime.setFont(FONT_SMALL); lblTime.setForeground(COLOR_TEXT_MUTED);
        lblTime.setHorizontalAlignment(SwingConstants.LEFT);
        lblTime.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(lblSchedule);
        card.add(Box.createVerticalStrut(2));
        card.add(lblMovie);
        card.add(Box.createVerticalStrut(5));
        card.add(lblDate);
        card.add(Box.createVerticalStrut(1));
        card.add(lblTime);
        return card;
    }

    // ─── Movie Poster Placeholder ─────────────────────────────────────────────
    /**
     * Membuat panel poster placeholder berwarna per film (dengan border-radius besar, judul, genre).
     */
    public static JPanel createMoviePoster(Movie movie, int height) {
        Color baseColor = (movie != null) ? ColorUtil.fromHex(movie.getPosterColor()) : new Color(59, 74, 107);
        Color darkColor = baseColor.darker();
        String title   = (movie != null) ? movie.getTitle()  : "Film";
        String genre   = (movie != null) ? movie.getGenre()  : "Genre";

        JPanel poster = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,       RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,  RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                int w = getWidth(), h = getHeight();

                // Background gradient
                GradientPaint gp = new GradientPaint(0, 0, baseColor, w, h, darkColor);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, w, h, 24, 24);

                // Lingkaran dekoratif di pojok kanan atas
                g2.setColor(new Color(255, 255, 255, 25));
                g2.fillOval(w - 80, -40, 130, 130);
                g2.fillOval(w - 30, h - 60, 90, 90);

                // Garis dekoratif bawah
                g2.setColor(new Color(0, 0, 0, 30));
                g2.fillRoundRect(0, h - 56, w, 56, 24, 24);
                // Tangkap sisi atas agar tidak ada arc di sini
                g2.fillRect(0, h - 40, w, 40);

                // Judul film
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
                String displayTitle = title.length() > 24 ? title.substring(0, 24) + "…" : title;
                g2.drawString(displayTitle, 16, h - 32);

                // Genre
                g2.setColor(new Color(255, 255, 255, 180));
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                String displayGenre = genre.length() > 28 ? genre.substring(0, 28) : genre;
                g2.drawString(displayGenre, 16, h - 15);

                g2.dispose();
            }
        };
        poster.setOpaque(false);
        poster.setPreferredSize(new Dimension(320, height));
        poster.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        poster.setAlignmentX(Component.LEFT_ALIGNMENT);
        return poster;
    }

    // ─── Poster Thumbnail kecil untuk Dashboard Card ─────────────────────────
    public static JPanel createMoviePosterThumbnail(Movie movie) {
        Color baseColor = (movie != null) ? ColorUtil.fromHex(movie.getPosterColor()) : new Color(59, 74, 107);
        Color darkColor = baseColor.darker();

        JPanel thumb = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, baseColor, 0, getHeight(), darkColor);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                // Dekorasi circle
                g2.setColor(new Color(255, 255, 255, 30));
                g2.fillOval(getWidth() - 30, -15, 60, 60);
                g2.setColor(new Color(0, 0, 0, 45));
                g2.fillRoundRect(0, getHeight() - 23, getWidth(), 23, 14, 14);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 8));
                FontMetrics fm = g2.getFontMetrics();
                String title = movie != null ? movie.getTitle() : "Film";
                while (title.length() > 3 && fm.stringWidth(title) > getWidth() - 8) {
                    title = title.substring(0, title.length() - 2) + "…";
                }
                g2.drawString(title, Math.max(4, (getWidth() - fm.stringWidth(title)) / 2), getHeight() - 8);
                g2.dispose();
            }
        };
        thumb.setOpaque(false);
        thumb.setPreferredSize(new Dimension(72, 100));
        thumb.setMinimumSize(new Dimension(72, 100));
        thumb.setMaximumSize(new Dimension(72, 100));
        return thumb;
    }

    // ─── Border Button ───────────────────────────────────────────────────────
    public static JButton createBorderButton(String text) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? new Color(228, 229, 234)
                          : getModel().isRollover() ? new Color(244, 245, 248)
                          : COLOR_BG);
                g2.fillRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 16, 16);
                g2.setColor(COLOR_DARK_BTN);
                g2.setStroke(new BasicStroke(1.4f));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 16, 16);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(COLOR_DARK_BTN);
        btn.setFocusPainted(false); btn.setBorderPainted(false);
        btn.setContentAreaFilled(false); btn.setOpaque(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(0, 44));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        return btn;
    }

    public static JButton createPillButton(String text) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Bedakan keadaan ditekan dan hover tanpa mengubah warna dasar tombol.
                Color background = getModel().isPressed() ? getBackground().darker()
                        : getModel().isRollover() ? getBackground().brighter() : getBackground();
                g2.setColor(background);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_SMALL);
        btn.setForeground(COLOR_TEXT_MAIN);
        btn.setBackground(COLOR_CARD_GRAY);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // ─── Curved Screen Panel ─────────────────────────────────────────────────
    public static JPanel createCurvedScreenPanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                g2.setColor(COLOR_TEXT_MAIN);
                FontMetrics fm = g2.getFontMetrics();
                String txt = "Screen";
                g2.drawString(txt, (w - fm.stringWidth(txt)) / 2, 13);

                g2.setColor(new Color(180, 182, 190));
                g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                QuadCurve2D curve = new QuadCurve2D.Float(32, 28, w / 2f, 14, w - 32, 28);
                g2.draw(curve);
                g2.setColor(COLOR_TEXT_MAIN);
                g2.fillOval(32 - 3, 28 - 3, 6, 6);
                g2.fillOval(w - 32 - 3, 28 - 3, 6, 6);
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(320, 38));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        panel.setAlignmentX(Component.CENTER_ALIGNMENT);
        return panel;
    }

    // ─── Modern TextField ────────────────────────────────────────────────────
    public static JTextField createModernTextField(String placeholder) {
        JTextField tf = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.setColor(hasFocus() ? COLOR_DARK_BTN : COLOR_BORDER);
                g2.setStroke(new BasicStroke(hasFocus() ? 1.8f : 1.1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.dispose();
                super.paintComponent(g);
                // Placeholder hanya digambar saat kolom kosong dan belum memiliki fokus.
                if (getText().isEmpty() && !hasFocus()) {
                    Graphics2D gp = (Graphics2D) g.create();
                    gp.setFont(FONT_BODY);
                    gp.setColor(new Color(158, 158, 165));
                    Insets ins = getInsets();
                    gp.drawString(placeholder, ins.left, getHeight() / 2 + 5);
                    gp.dispose();
                }
            }
        };
        tf.setOpaque(false);
        tf.setFont(FONT_BODY); tf.setForeground(COLOR_TEXT_MAIN);
        tf.setBorder(BorderFactory.createEmptyBorder(9, 13, 9, 13));
        tf.setPreferredSize(new Dimension(0, 40));
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        tf.setAlignmentX(Component.LEFT_ALIGNMENT);
        return tf;
    }

    // ─── Badge ───────────────────────────────────────────────────────────────
    public static JLabel createBadge(String text) {
        JLabel badge = new JLabel(text, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(238, 240, 244));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        badge.setOpaque(false);
        badge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        badge.setForeground(new Color(58, 58, 65));
        badge.setBorder(BorderFactory.createEmptyBorder(4, 9, 4, 9));
        return badge;
    }

    // ─── Section Label ───────────────────────────────────────────────────────
    public static JLabel createSectionLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_SUBTITLE);
        lbl.setForeground(COLOR_TEXT_MAIN);
        return lbl;
    }
}
