package view;

import controller.CinemaController;
import model.Movie;
import model.Schedule;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Layar pemilihan kursi dengan status kursi yang dibaca dari database. */
public class ChooseSeatsView extends JPanel {
    // Daftar pilihan berubah mengikuti klik kursi dan menjadi data checkout.
    private Movie movie;
    private Schedule schedule;
    private CinemaController controller;
    private ViewNavigator navigator;
    private List<Integer> selectedSeats = new ArrayList<>();

    public ChooseSeatsView(Movie movie, Schedule schedule, CinemaController controller, ViewNavigator navigator) {
        this.movie = movie;
        this.schedule = schedule;
        this.controller = controller;
        this.navigator = navigator;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(UIComponents.COLOR_BG);
        setAlignmentX(Component.LEFT_ALIGNMENT);

        initUI();
    }

    private void initUI() {
        // Header dengan tombol Back ke Detail Film
        JPanel headerPanel = UIComponents.createHeader("Pilih Kursi", () -> navigator.showMovieDetailView(movie, schedule));
        headerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(headerPanel);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(UIComponents.COLOR_BG);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(4, 16, 20, 16));
        contentPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        // 1. Schedule Card
        JPanel schedCard = UIComponents.createScheduleCard(movie, schedule);
        contentPanel.add(schedCard);
        contentPanel.add(Box.createVerticalStrut(12));

        // 2. Layar Bioskop Melengkung ("Screen")
        JPanel screenPanel = UIComponents.createCurvedScreenPanel();
        contentPanel.add(screenPanel);
        contentPanel.add(Box.createVerticalStrut(14));

        // 3. Grid Kursi Bioskop (2 Blok dengan Lorong di Tengah, Total 30 Kursi)
        List<Integer> bookedSeats = controller.getBookedSeats(schedule.getId());

        JPanel seatsMainContainer = new JPanel(new GridLayout(5, 7, 3, 6));
        seatsMainContainer.setOpaque(false);
        seatsMainContainer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 210));
        seatsMainContainer.setPreferredSize(new Dimension(300, 210));
        seatsMainContainer.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSeatCount = new JLabel("0 kursi", SwingConstants.RIGHT);
        lblSeatCount.setFont(UIComponents.FONT_BOLD_MD);

        JLabel lblTotalCost = new JLabel("Rp 0", SwingConstants.RIGHT);
        lblTotalCost.setFont(UIComponents.FONT_SUBTITLE);
        lblTotalCost.setForeground(UIComponents.COLOR_SUCCESS);

        int seatNum = 1;
        for (int row = 0; row < 5; row++) {
            // 3 Kursi Blok Kiri
            for (int col = 0; col < 3; col++) {
                boolean isBooked = bookedSeats.contains(seatNum);
                SeatButton btn = new SeatButton(seatNum, isBooked);
                int currentSeat = seatNum;
                btn.addActionListener(e -> {
                    // Sinkronkan daftar kursi terpilih dan hitung ulang ringkasan setelah setiap klik.
                    if (btn.isSelected()) {
                        selectedSeats.add(currentSeat);
                    } else {
                        selectedSeats.remove(Integer.valueOf(currentSeat));
                    }
                    lblSeatCount.setText(selectedSeats.size() + " kursi");
                    double total = selectedSeats.size() * movie.getPrice();
                    lblTotalCost.setText("Rp " + String.format("%,.0f", total));
                });
                seatsMainContainer.add(btn);
                seatNum++;
            }

            // Lorong tengah (Aisle)
            JLabel lblAisle = new JLabel("", SwingConstants.CENTER);
            lblAisle.setOpaque(false);
            lblAisle.setPreferredSize(new Dimension(12, 38));
            seatsMainContainer.add(lblAisle);

            // 3 Kursi Blok Kanan
            for (int col = 0; col < 3; col++) {
                boolean isBooked = bookedSeats.contains(seatNum);
                SeatButton btn = new SeatButton(seatNum, isBooked);
                int currentSeat = seatNum;
                btn.addActionListener(e -> {
                    if (btn.isSelected()) {
                        selectedSeats.add(currentSeat);
                    } else {
                        selectedSeats.remove(Integer.valueOf(currentSeat));
                    }
                    lblSeatCount.setText(selectedSeats.size() + " kursi");
                    double total = selectedSeats.size() * movie.getPrice();
                    lblTotalCost.setText("Rp " + String.format("%,.0f", total));
                });
                seatsMainContainer.add(btn);
                seatNum++;
            }
        }

        contentPanel.add(seatsMainContainer);
        contentPanel.add(Box.createVerticalStrut(14));

        // 4. Legend Kursi
        JPanel legendPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        legendPanel.setOpaque(false);
        legendPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        legendPanel.add(createLegendItem(UIComponents.COLOR_SEAT_AVAILABLE, "Tersedia"));
        legendPanel.add(createLegendItem(UIComponents.COLOR_SEAT_RESERVED, "Terisi"));
        legendPanel.add(createLegendItem(UIComponents.COLOR_SEAT_SELECTED, "Dipilih"));
        contentPanel.add(legendPanel);
        contentPanel.add(Box.createVerticalStrut(20));

        // 5. Ringkasan Kursi & Tagihan, mengikuti tata letak halaman data pemesan
        JPanel summaryBox = new JPanel(new GridLayout(2, 2, 8, 4)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(248, 249, 250));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(UIComponents.COLOR_BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        summaryBox.setOpaque(false);
        summaryBox.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        summaryBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        summaryBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSeats = new JLabel("Kursi Dipilih:");
        lblSeats.setFont(UIComponents.FONT_SMALL);
        lblSeats.setForeground(UIComponents.COLOR_TEXT_MUTED);

        JLabel lblTotal = new JLabel("Total Tagihan:");
        lblTotal.setFont(UIComponents.FONT_SMALL);
        lblTotal.setForeground(UIComponents.COLOR_TEXT_MUTED);

        summaryBox.add(lblSeats);
        summaryBox.add(lblSeatCount);
        summaryBox.add(lblTotal);
        summaryBox.add(lblTotalCost);

        JButton btnBookNow = UIComponents.createBorderButton("Book Now");
        btnBookNow.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnBookNow.addActionListener(e -> {
            // Cegah checkout kosong; kursi hanya diteruskan bila minimal satu dipilih.
            if (selectedSeats.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Silakan pilih minimal 1 kursi terlebih dahulu!");
                return;
            }
            navigator.showCheckoutView(movie, schedule, selectedSeats);
        });

        contentPanel.add(summaryBox);
        contentPanel.add(Box.createVerticalStrut(16));
        contentPanel.add(btnBookNow);

        add(contentPanel);
    }

    private JPanel createLegendItem(Color color, String text) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        item.setOpaque(false);
        JPanel box = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 4, 4);
                g2.dispose();
            }
        };
        box.setPreferredSize(new Dimension(13, 13));
        box.setOpaque(false);

        JLabel lbl = new JLabel(text);
        lbl.setFont(UIComponents.FONT_SMALL);
        lbl.setForeground(UIComponents.COLOR_TEXT_MUTED);

        item.add(box);
        item.add(lbl);
        return item;
    }
}
