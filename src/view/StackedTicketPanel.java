package view;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

/** Komponen gambar khusus untuk mencetak tata letak tiket dan barcode dekoratif. */
public class StackedTicketPanel extends JPanel {
    // Nilai ini menjadi konten tiket saat paintComponent menggambar ulang komponen.
    private String movieName;
    private String date;
    private String time;
    private int totalSeats;
    private String seatNumbers;
    private String bookingCode;
    private String customerName;

    public StackedTicketPanel(String movieName, String date, String time, int totalSeats, String seatNumbers, String bookingCode, String customerName) {
        this.movieName = movieName;
        this.date = date;
        this.time = time;
        this.totalSeats = totalSeats;
        this.seatNumbers = seatNumbers;
        this.bookingCode = bookingCode;
        this.customerName = customerName;
        setOpaque(false);
        setPreferredSize(new Dimension(0, 400));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 400));
        setAlignmentX(Component.CENTER_ALIGNMENT);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        // Ukuran tiket dibatasi dan dipusatkan agar tetap proporsional di berbagai lebar layar.
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int panelW = getWidth();
        int panelH = getHeight();

        int ticketW = Math.min(340, panelW - 12);
        int ticketH = 380;
        int centerX = panelW / 2;
        int centerY = panelH / 2;
        int frontX = centerX - ticketW / 2;
        int frontY = centerY - ticketH / 2;
        drawFrontTicket(g2, frontX, frontY, ticketW, ticketH);

        g2.dispose();
    }

    private void drawFrontTicket(Graphics2D g2, int x, int y, int w, int h) {
        g2.setColor(new Color(0, 0, 0, 20));
        g2.fillRoundRect(x - 2, y + 4, w + 4, h + 4, 20, 20);

        int notchY = y + 292;
        int notchR = 12;

        Area ticketShape = new Area(new RoundRectangle2D.Float(x, y, w, h, 18, 18));
        Area notchLeft = new Area(new Ellipse2D.Float(x - notchR, notchY - notchR, notchR * 2, notchR * 2));
        Area notchRight = new Area(new Ellipse2D.Float(x + w - notchR, notchY - notchR, notchR * 2, notchR * 2));
        ticketShape.subtract(notchLeft);
        ticketShape.subtract(notchRight);

        g2.setColor(new Color(255, 253, 240));
        g2.fill(ticketShape);

        g2.setColor(new Color(210, 205, 190));
        g2.setStroke(new BasicStroke(1.4f));
        g2.draw(ticketShape);

        g2.setColor(new Color(24, 24, 27));
        g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
        FontMetrics fm = g2.getFontMetrics();
        String header = "E - Ticket";
        g2.drawString(header, x + (w - fm.stringWidth(header)) / 2, y + 32);

        int contentX = x + 20;
        int curY = y + 62;

        g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        g2.setColor(new Color(120, 120, 125));
        g2.drawString("Judul Film", contentX, curY);
        curY += 15;
        g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
        g2.setColor(new Color(24, 24, 27));
        String titleDisplay = movieName.length() > 22 ? movieName.substring(0, 22) + "..." : movieName;
        g2.drawString(titleDisplay, contentX, curY);

        curY += 20;
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        g2.setColor(new Color(120, 120, 125));
        g2.drawString("Nama Pemesan:", contentX, curY);
        curY += 15;
        g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
        g2.setColor(new Color(24, 24, 27));
        String customerDisplay = customerName.length() > 34 ? customerName.substring(0, 31) + "..." : customerName;
        g2.drawString(customerDisplay, contentX, curY);

        curY += 26;
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        g2.setColor(new Color(120, 120, 125));
        g2.drawString("Tanggal:", contentX, curY);
        g2.drawString("Jam:", contentX + 145, curY);

        curY += 15;
        g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
        g2.setColor(new Color(24, 24, 27));
        g2.drawString(date, contentX, curY);
        g2.drawString(time, contentX + 145, curY);

        curY += 24;
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        g2.setColor(new Color(120, 120, 125));
        g2.drawString("Jumlah Kursi:", contentX, curY);
        g2.drawString("Nomor Kursi:", contentX + 145, curY);

        curY += 15;
        g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
        g2.setColor(new Color(24, 24, 27));
        g2.drawString(String.valueOf(totalSeats), contentX, curY);
        String seatDisplay = seatNumbers.length() > 14 ? seatNumbers.substring(0, 14) + "..." : seatNumbers;
        g2.drawString(seatDisplay, contentX + 145, curY);

        curY += 24;
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        g2.setColor(new Color(120, 120, 125));
        g2.drawString("Status Pembayaran: Berhasil", contentX, curY);

        curY += 15;
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        g2.setColor(new Color(24, 24, 27));
        g2.drawString("Kode: " + bookingCode, contentX, curY);

        Stroke dashed = new BasicStroke(1.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10.0f, new float[]{4.0f, 4.0f}, 0.0f);
        g2.setStroke(dashed);
        g2.setColor(new Color(180, 175, 165));
        g2.drawLine(x + notchR + 2, notchY, x + w - notchR - 2, notchY);

        int barcodeY = notchY + 16;
        int barcodeH = 42;
        int barcodeX = x + 30;
        int barcodeW = w - 60;

        // Seed dari kode membuat pola barcode dekoratif konsisten untuk tiket yang sama.
        java.util.Random rand = new java.util.Random(bookingCode.hashCode());
        int currBx = barcodeX;
        g2.setColor(new Color(30, 30, 35));
        while (currBx < barcodeX + barcodeW) {
            int lineW = rand.nextInt(3) + 1;
            int gap = rand.nextInt(3) + 1;
            g2.fillRect(currBx, barcodeY, lineW, barcodeH);
            currBx += lineW + gap;
        }

        g2.setFont(new Font("Monospaced", Font.BOLD, 11));
        g2.setColor(new Color(40, 40, 45));
        FontMetrics fmCode = g2.getFontMetrics();
        g2.drawString(bookingCode, x + (w - fmCode.stringWidth(bookingCode)) / 2, barcodeY + barcodeH + 16);
    }
}
