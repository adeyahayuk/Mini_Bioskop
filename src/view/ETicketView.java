package view;

import model.Movie;
import model.Schedule;
import service.TicketService;
import view.util.ScheduleFormatter;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/**
 * Menampilkan tiket digital dan menyediakan salinan teks yang dapat diunduh.
 */
public class ETicketView extends BaseView {
    // Data berikut membentuk isi tiket yang ditampilkan maupun diekspor.
    private String bookingCode;
    private String customerName;
    private Movie movie;
    private Schedule schedule;
    private List<Integer> seats;

    public ETicketView(String bookingCode, String customerName, Movie movie, Schedule schedule, List<Integer> seats, ViewNavigator navigator) {
        super(navigator);
        this.bookingCode = bookingCode;
        this.customerName = customerName;
        this.movie = movie;
        this.schedule = schedule;
        this.seats = seats;
        init();
    }

    @Override
    protected String getTitle() {
        return "E-Ticket";
    }

    @Override
    protected Runnable getBackAction() {
        return navigator::showDashboardView;
    }

    @Override
    protected void buildContent(JPanel contentPanel) {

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
                ScheduleFormatter.date(schedule),
                ScheduleFormatter.time12h(schedule),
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
                Path file = new TicketService().writeTicket(bookingCode, customerName, movie, schedule, seats);
                JOptionPane.showMessageDialog(this,
                        "E-Ticket berhasil diunduh ke file:\n" + file,
                        "Unduh Berhasil",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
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

    }
}
