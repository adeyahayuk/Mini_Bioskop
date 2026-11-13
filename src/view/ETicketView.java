package view;

import model.Movie;
import model.Schedule;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.util.List;

/** Menampilkan tiket digital dan menyediakan salinan teks yang dapat diunduh. */
public class ETicketView extends JPanel {
    // Data berikut membentuk isi tiket yang ditampilkan maupun diekspor.
    private String bookingCode;
    private String customerName;
    private Movie movie;
    private Schedule schedule;
    private List<Integer> seats;
    private ViewNavigator navigator;

    public ETicketView(String bookingCode, String customerName, Movie movie, Schedule schedule, List<Integer> seats, ViewNavigator navigator) {
        this.bookingCode = bookingCode;
        this.customerName = customerName;
        this.movie = movie;
        this.schedule = schedule;
        this.seats = seats;
        this.navigator = navigator;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(UIComponents.COLOR_BG);
        setAlignmentX(Component.LEFT_ALIGNMENT);

        initUI();
    }

    private void initUI() {
        // Header dengan tombol Back ke Dashboard
        JPanel headerPanel = UIComponents.createHeader("E-Ticket", () -> navigator.showDashboardView());
        headerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(headerPanel);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(UIComponents.COLOR_BG);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(4, 16, 20, 16));
        contentPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        // 1. Instruction Header & Text
        JLabel lblInstructionHeader = new JLabel("Petunjuk");
        lblInstructionHeader.setFont(UIComponents.FONT_SUBTITLE);
        lblInstructionHeader.setForeground(UIComponents.COLOR_TEXT_MAIN);
        lblInstructionHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(lblInstructionHeader);
        contentPanel.add(Box.createVerticalStrut(4));

        JTextArea txtInstruction = new JTextArea("Tunjukkan e-ticket ini kepada petugas saat masuk studio. Pastikan kode barcode terlihat jelas untuk dipindai.");
        txtInstruction.setFont(UIComponents.FONT_SMALL);
        txtInstruction.setForeground(UIComponents.COLOR_TEXT_MUTED);
        txtInstruction.setLineWrap(true);
        txtInstruction.setWrapStyleWord(true);
        txtInstruction.setEditable(false);
        txtInstruction.setOpaque(false);
        txtInstruction.setBorder(null);
        txtInstruction.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtInstruction.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        txtInstruction.setPreferredSize(new Dimension(300, 44));
        contentPanel.add(txtInstruction);
        contentPanel.add(Box.createVerticalStrut(8));

        // 2. Stacked E-Tickets Component
        String seatNumbersStr = seats.toString().replace("[", "").replace("]", "");
        StackedTicketPanel ticketPanel = new StackedTicketPanel(
                movie.getTitle(),
                schedule.getFormattedDate(),
                schedule.getFormattedTime12h(),
                seats.size(),
                seatNumbersStr,
                bookingCode,
                customerName
        );
        contentPanel.add(ticketPanel);
        contentPanel.add(Box.createVerticalStrut(14));

        // 3. Tombol Download E-Ticket
        JButton btnDownload = UIComponents.createBorderButton("Download E-Ticket");
        btnDownload.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnDownload.addActionListener(e -> {
            try {
                // Simpan salinan teks sederhana di direktori kerja aplikasi.
                String filename = "ETicket_" + bookingCode + ".txt";
                File file = new File(filename);
                try (FileWriter writer = new FileWriter(file)) {
                    writer.write("=========================================\n");
                    writer.write("           E-TICKET BIOSKOP MINI         \n");
                    writer.write("=========================================\n");
                    writer.write("Booking Code   : " + bookingCode + "\n");
                    writer.write("Nama Pemesan   : " + customerName + "\n");
                    writer.write("Judul Film     : " + movie.getTitle() + "\n");
                    writer.write("Jadwal Tayang  : " + schedule.getFormattedDate() + " - " + schedule.getFormattedTime12h() + "\n");
                    writer.write("Jumlah Kursi   : " + seats.size() + "\n");
                    writer.write("Nomor Kursi    : " + seatNumbersStr + "\n");
                    writer.write("Status Bayar   : BERHASIL (LUNAS via QRIS)\n");
                    writer.write("=========================================\n");
                    writer.write("Tunjukkan file ini saat memasuki studio.\n");
                }
                JOptionPane.showMessageDialog(this,
                        "E-Ticket berhasil diunduh ke file:\n" + file.getAbsolutePath(),
                        "Unduh Berhasil",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal mengunduh tiket: " + ex.getMessage());
            }
        });
        contentPanel.add(btnDownload);
        contentPanel.add(Box.createVerticalStrut(8));

        // 4. Tombol Selesai & Kembali ke Dashboard
        JButton btnHome = UIComponents.createBorderButton("Kembali ke Dashboard");
        btnHome.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnHome.addActionListener(e -> navigator.showDashboardView());
        contentPanel.add(btnHome);

        add(contentPanel);
    }
}
