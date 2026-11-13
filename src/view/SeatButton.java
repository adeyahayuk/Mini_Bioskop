package view;

import javax.swing.*;
import java.awt.*;

/** Tombol kursi khusus yang menggambar status tersedia, dipilih, atau sudah dipesan. */
public class SeatButton extends JToggleButton {
    // Status reservasi berasal dari database dan membuat kursi tidak dapat dipilih.
    private int seatNumber;
    private boolean isReserved;

    public SeatButton(int seatNumber, boolean isReserved) {
        this.seatNumber = seatNumber;
        this.isReserved = isReserved;
        setPreferredSize(new Dimension(34, 36));
        setMargin(new Insets(0, 0, 0, 0));
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(isReserved ? Cursor.getDefaultCursor() : new Cursor(Cursor.HAND_CURSOR));
        setEnabled(!isReserved);
        setToolTipText(isReserved ? "Kursi " + seatNumber + " (Sudah dipesan)" : "Kursi " + seatNumber + " (Tersedia)");
    }

    public int getSeatNumber() {
        return seatNumber;
    }

    public boolean isReserved() {
        return isReserved;
    }

    @Override
    protected void paintComponent(Graphics g) {
        // Warna visual mengikuti prioritas status: terpesan, pilihan pengguna, lalu tersedia.
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        Color fillColor;
        Color borderColor;
        Color textColor;

        if (isReserved) {
            fillColor = UIComponents.COLOR_SEAT_RESERVED;
            borderColor = new Color(107, 114, 128);
            textColor = Color.WHITE;
        } else if (isSelected()) {
            fillColor = UIComponents.COLOR_SEAT_SELECTED;
            borderColor = Color.BLACK;
            textColor = Color.WHITE;
        } else {
            fillColor = UIComponents.COLOR_SEAT_AVAILABLE;
            borderColor = new Color(209, 213, 219);
            textColor = new Color(75, 85, 99);
        }

        int padX = 3;
        int padY = 2;
        int seatW = w - (padX * 2);
        int seatH = h - (padY * 2);

        // 1. Sandaran Kursi (Backrest)
        g2.setColor(fillColor);
        g2.fillRoundRect(padX + 2, padY, seatW - 4, seatH - 8, 8, 8);
        g2.setColor(borderColor);
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawRoundRect(padX + 2, padY, seatW - 4, seatH - 8, 8, 8);

        // 2. Dudukan Bawah (Cushion)
        g2.setColor(fillColor);
        g2.fillRoundRect(padX, padY + seatH - 12, seatW, 10, 6, 6);
        g2.setColor(borderColor);
        g2.drawRoundRect(padX, padY + seatH - 12, seatW, 10, 6, 6);

        // 3. Nomor Kursi
        g2.setColor(textColor);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
        FontMetrics fm = g2.getFontMetrics();
        String text = String.valueOf(seatNumber);
        int tx = (w - fm.stringWidth(text)) / 2;
        int ty = (h - 6) / 2 + fm.getAscent() / 2;
        g2.drawString(text, tx, ty);

        g2.dispose();
    }
}
