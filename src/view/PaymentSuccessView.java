package view;

import model.Movie;
import model.Schedule;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.List;

/** Ringkasan pembayaran berhasil dan tautan menuju e-ticket. */
public class PaymentSuccessView extends JPanel {
    // Salinan kursi mencegah perubahan dari layar lain mengubah ringkasan yang ditampilkan.
    private final String bookingCode;
    private final String customerName;
    private final Movie movie;
    private final Schedule schedule;
    private final List<Integer> seats;
    private final ViewNavigator navigator;

    public PaymentSuccessView(String bookingCode, String customerName, Movie movie, Schedule schedule,
                              List<Integer> seats, ViewNavigator navigator) {
        this.bookingCode = bookingCode;
        this.customerName = customerName;
        this.movie = movie;
        this.schedule = schedule;
        this.seats = new ArrayList<>(seats);
        this.navigator = navigator;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(UIComponents.COLOR_BG);
        setAlignmentX(Component.LEFT_ALIGNMENT);
        initUI();
    }

    private void initUI() {
        JPanel header = UIComponents.createHeader("Pembayaran Berhasil", navigator::showDashboardView);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(header);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(UIComponents.COLOR_BG);
        content.setBorder(BorderFactory.createEmptyBorder(20, 16, 24, 16));
        content.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        JPanel successMarkContainer = new JPanel(new GridBagLayout());
        successMarkContainer.setOpaque(false);
        successMarkContainer.setAlignmentX(Component.LEFT_ALIGNMENT);
        successMarkContainer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));
        successMarkContainer.setPreferredSize(new Dimension(320, 96));
        successMarkContainer.add(new SuccessMark());
        content.add(successMarkContainer);
        content.add(Box.createVerticalStrut(12));

        JLabel title = new JLabel("Pembayaran Berhasil!");
        title.setFont(new Font("Segoe UI", Font.BOLD, 21));
        title.setForeground(UIComponents.COLOR_SUCCESS);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        title.setMaximumSize(new Dimension(Integer.MAX_VALUE, title.getPreferredSize().height));
        content.add(title);
        content.add(Box.createVerticalStrut(6));

        JLabel message = new JLabel("E-ticket Anda sudah siap.");
        message.setFont(UIComponents.FONT_BODY);
        message.setForeground(UIComponents.COLOR_TEXT_MUTED);
        message.setHorizontalAlignment(SwingConstants.CENTER);
        message.setAlignmentX(Component.LEFT_ALIGNMENT);
        message.setMaximumSize(new Dimension(Integer.MAX_VALUE, message.getPreferredSize().height));
        content.add(message);
        content.add(Box.createVerticalStrut(22));

        JPanel movieDetailsCard = UIComponents.createScheduleCard(movie, schedule);
        movieDetailsCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        movieDetailsCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 112));
        content.add(movieDetailsCard);
        content.add(Box.createVerticalStrut(12));

        JLabel code = new JLabel("Kode pemesanan: " + bookingCode);
        code.setFont(UIComponents.FONT_BOLD_MD);
        code.setForeground(UIComponents.COLOR_TEXT_MAIN);
        code.setAlignmentX(Component.LEFT_ALIGNMENT);
        code.setMaximumSize(new Dimension(Integer.MAX_VALUE, code.getPreferredSize().height));
        content.add(code);

        JLabel seatInfo = new JLabel("Kursi: " + seats.toString().replace("[", "").replace("]", ""));
        seatInfo.setFont(UIComponents.FONT_BODY);
        seatInfo.setForeground(UIComponents.COLOR_TEXT_MUTED);
        seatInfo.setAlignmentX(Component.LEFT_ALIGNMENT);
        seatInfo.setMaximumSize(new Dimension(Integer.MAX_VALUE, seatInfo.getPreferredSize().height));
        content.add(Box.createVerticalStrut(4));
        content.add(seatInfo);
        content.add(Box.createVerticalStrut(20));

        JButton ticketButton = UIComponents.createBorderButton("Lihat E-Ticket");
        ticketButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        ticketButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        ticketButton.addActionListener(e -> navigator.showETicketView(
                bookingCode, customerName, movie, schedule, seats));
        content.add(ticketButton);

        add(content);
    }

    private static class SuccessMark extends JPanel {
        // Progress animasi bertambah bertahap sampai lingkaran dan tanda centang selesai.
        private float progress;

        SuccessMark() {
            setOpaque(false);
            setPreferredSize(new Dimension(96, 96));
            setMinimumSize(new Dimension(96, 96));
            setMaximumSize(new Dimension(96, 96));
            Timer animation = new Timer(16, e -> {
                progress = Math.min(1f, progress + 0.035f);
                repaint();
                if (progress >= 1f) {
                    // Timer dihentikan setelah animasi selesai agar tidak terus memakai event loop.
                    ((Timer) e.getSource()).stop();
                }
            });
            animation.start();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int inset = 7;
            int diameter = Math.min(getWidth(), getHeight()) - inset * 2;
            g2.setColor(new Color(220, 252, 231));
            g2.fillOval(inset, inset, diameter, diameter);
            g2.setColor(UIComponents.COLOR_SUCCESS);
            g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawArc(inset, inset, diameter, diameter, 90, (int) (-360 * progress));

            if (progress > 0.35f) {
                float tickProgress = Math.min(1f, (progress - 0.35f) / 0.65f);
                Path2D tick = new Path2D.Float();
                tick.moveTo(29, 49);
                tick.lineTo(42, 61);
                tick.lineTo(68, 34);
                g2.setClip(0, 0, (int) (getWidth() * tickProgress), getHeight());
                g2.draw(tick);
            }
            g2.dispose();
        }
    }
}
