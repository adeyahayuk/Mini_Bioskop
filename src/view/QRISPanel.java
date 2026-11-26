package view;

import controller.PaymentPolicy;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/** Panel QRIS dengan penghitung waktu dan callback saat batas pembayaran tercapai. */
public class QRISPanel extends JPanel {
    // Waktu dihitung dalam detik; timer Swing memperbarui label setiap satu detik.
    private int secondsLeft = PaymentPolicy.PAYMENT_TIMEOUT_SECONDS;
    private Timer countdownTimer;
    private final Runnable onTimeoutCallback;
    private JLabel lblTimer;

    public QRISPanel(double totalPrice, Runnable onTimeoutCallback) {
        this.onTimeoutCallback = onTimeoutCallback;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        setAlignmentX(Component.LEFT_ALIGNMENT);
        setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        initUI(totalPrice);
        initTimer();
    }

    private void initUI(double totalPrice) {
        JPanel timerBox = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 7));
        timerBox.setBackground(new Color(254, 242, 242));
        timerBox.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(248, 113, 113), 1, true),
                BorderFactory.createEmptyBorder(2, 8, 2, 8)));
        timerBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        timerBox.setPreferredSize(new Dimension(320, 40));
        timerBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblClock = new JLabel("⏱");
        lblClock.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 15));
        lblClock.setForeground(new Color(220, 38, 38));

        lblTimer = new JLabel("Sisa Waktu Pembayaran: 10:00");
        lblTimer.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTimer.setForeground(new Color(220, 38, 38));
        timerBox.add(lblClock);
        timerBox.add(lblTimer);
        add(timerBox);
        add(Box.createVerticalStrut(10));

        JPanel imageCard = new JPanel(new BorderLayout());
        imageCard.setBackground(Color.WHITE);
        imageCard.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(UIComponents.COLOR_BORDER, 1, true),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)));
        imageCard.setAlignmentX(Component.CENTER_ALIGNMENT);

        BufferedImage qrisImage = loadQrisImage();
        if (qrisImage != null) {
            int imageWidth = 320;
            int imageHeight = (int) Math.round(imageWidth * (double) qrisImage.getHeight() / qrisImage.getWidth());
            JPanel imageLabel = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                    double scale = Math.min((double) getWidth() / qrisImage.getWidth(),
                            (double) getHeight() / qrisImage.getHeight());
                    int width = (int) (qrisImage.getWidth() * scale);
                    int height = (int) (qrisImage.getHeight() * scale);
                    g2.drawImage(qrisImage, (getWidth() - width) / 2, (getHeight() - height) / 2, width, height, null);
                    g2.dispose();
                }
            };
            imageLabel.setOpaque(false);
            imageLabel.setPreferredSize(new Dimension(imageWidth, imageHeight));
            imageLabel.setMinimumSize(new Dimension(0, 0));
            imageCard.add(imageLabel, BorderLayout.CENTER);
            imageCard.setPreferredSize(new Dimension(imageWidth + 10, imageHeight + 10));
        } else {
            JLabel errorLabel = new JLabel(
                    "<html><center>Gambar QRIS tidak dapat dimuat.<br>Pastikan file assets/qris-payment.png tersedia.</center></html>",
                    SwingConstants.CENTER);
            errorLabel.setFont(UIComponents.FONT_BODY);
            errorLabel.setForeground(UIComponents.COLOR_DANGER);
            imageCard.add(errorLabel, BorderLayout.CENTER);
            imageCard.setPreferredSize(new Dimension(360, 260));
        }
        imageCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, imageCard.getPreferredSize().height));
        imageCard.setMinimumSize(new Dimension(0, 0));
        imageCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(imageCard);
        add(Box.createVerticalStrut(8));

        JLabel lblAmountTitle = new JLabel("Total pembayaran");
        lblAmountTitle.setFont(UIComponents.FONT_SMALL);
        lblAmountTitle.setForeground(UIComponents.COLOR_TEXT_MUTED);
        lblAmountTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(lblAmountTitle);

        JLabel lblAmount = new JLabel("Rp " + String.format("%,.0f", totalPrice));
        lblAmount.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblAmount.setForeground(UIComponents.COLOR_TEXT_MAIN);
        lblAmount.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(lblAmount);
        add(Box.createVerticalStrut(4));

        JLabel lblHint = new JLabel(
                "<html><center>Scan QRIS menggunakan aplikasi pembayaran Anda.</center></html>",
                SwingConstants.CENTER);
        lblHint.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblHint.setForeground(UIComponents.COLOR_TEXT_MUTED);
        lblHint.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblHint.setMaximumSize(new Dimension(360, 36));
        add(lblHint);
    }

    private BufferedImage loadQrisImage() {
        // Gambar dibaca dari aset lokal; kegagalan ditangani dengan tampilan pengganti di UI.
        File imageFile = new File("assets/qris-payment.png");
        try {
            return ImageIO.read(imageFile);
        } catch (IOException e) {
            System.err.println("Unable to load QRIS image from " + imageFile.getPath() + ": " + e.getMessage());
            return null;
        }
    }

    private void initTimer() {
        countdownTimer = new Timer(1000, e -> {
            secondsLeft--;
            if (secondsLeft <= 0) {
                // Hentikan timer lebih dulu agar callback kedaluwarsa hanya dipicu sekali.
                stopTimer();
                lblTimer.setText("Sisa Waktu: 00:00 - Waktu Habis!");
                if (onTimeoutCallback != null) onTimeoutCallback.run();
            } else {
                lblTimer.setText(String.format("Sisa Waktu Pembayaran: %02d:%02d",
                        secondsLeft / 60, secondsLeft % 60));
            }
        });
        countdownTimer.start();
    }

    public void stopTimer() {
        if (countdownTimer != null && countdownTimer.isRunning()) countdownTimer.stop();
    }
}
