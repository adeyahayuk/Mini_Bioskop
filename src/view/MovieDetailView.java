package view;

import controller.CinemaController;
import model.Movie;
import model.Schedule;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/** Rincian film dan pilihan jadwal sebelum pengguna memilih kursi. */
public class MovieDetailView extends JPanel {
    // Jadwal awal dipilih otomatis bila pengguna datang dari tombol waktu dashboard.
    private Movie movie;
    private Schedule selectedSchedule;
    private CinemaController controller;
    private ViewNavigator navigator;

    public MovieDetailView(Movie movie, Schedule preselectedSchedule, CinemaController controller, ViewNavigator navigator) {
        this.movie = movie;
        this.selectedSchedule = preselectedSchedule;
        this.controller = controller;
        this.navigator = navigator;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(UIComponents.COLOR_BG);
        setAlignmentX(Component.LEFT_ALIGNMENT);

        initUI();
    }

    private void initUI() {
        // Header dengan tombol Back ke Dashboard
        JPanel headerPanel = UIComponents.createHeader("Rincian Film", () -> navigator.showDashboardView());
        headerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(headerPanel);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(UIComponents.COLOR_BG);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(4, 16, 20, 16));
        contentPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        contentPanel.add(UIComponents.createMoviePoster(movie, 180));
        contentPanel.add(Box.createVerticalStrut(12));

        // 2. Movie Title & Director
        JLabel lblTitle = new JLabel(movie.getTitle());
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(UIComponents.COLOR_TEXT_MAIN);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblDirector = new JLabel("Film Indonesia • " + movie.getDirector());
        lblDirector.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblDirector.setForeground(UIComponents.COLOR_TEXT_MUTED);
        lblDirector.setAlignmentX(Component.LEFT_ALIGNMENT);

        contentPanel.add(lblTitle);
        contentPanel.add(Box.createVerticalStrut(2));
        contentPanel.add(lblDirector);
        contentPanel.add(Box.createVerticalStrut(8));

        // 3. Badges Row: Action, IMDB, Durasi
        JPanel badgesRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        badgesRow.setOpaque(false);
        badgesRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        badgesRow.add(UIComponents.createBadge(movie.getGenre()));
        badgesRow.add(UIComponents.createBadge(movie.getRating()));
        badgesRow.add(UIComponents.createBadge("🕐 " + movie.getDuration()));
        contentPanel.add(badgesRow);
        contentPanel.add(Box.createVerticalStrut(14));

        // 4. Cast Section (Avatar kotak bulat horizontal seperti di foto 3)
        JLabel lblCastHeader = new JLabel("Pemeran");
        lblCastHeader.setFont(UIComponents.FONT_SUBTITLE);
        lblCastHeader.setForeground(UIComponents.COLOR_TEXT_MAIN);
        lblCastHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(lblCastHeader);
        contentPanel.add(Box.createVerticalStrut(6));

        JPanel castRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        castRow.setOpaque(false);
        castRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        String[] castList = {"Cast 1", "Cast 2", "Cast 3", "Cast 4", "Cast 5"};
        for (String cName : castList) {
            JPanel avatarBox = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(225, 227, 232));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                    g2.setColor(new Color(140, 140, 145));
                    int aw = getWidth();
                    g2.fillOval((aw - 14) / 2, 7, 14, 14);
                    g2.fillArc((aw - 24) / 2, 21, 24, 20, 0, 180);
                    g2.dispose();
                }
            };
            avatarBox.setPreferredSize(new Dimension(44, 44));
            avatarBox.setOpaque(false);
            avatarBox.setToolTipText(cName);
            castRow.add(avatarBox);
        }
        contentPanel.add(castRow);
        contentPanel.add(Box.createVerticalStrut(14));

        // 5. About the Movie Section
        JLabel lblAboutHeader = new JLabel("Tentang Film");
        lblAboutHeader.setFont(UIComponents.FONT_SUBTITLE);
        lblAboutHeader.setForeground(UIComponents.COLOR_TEXT_MAIN);
        lblAboutHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(lblAboutHeader);
        contentPanel.add(Box.createVerticalStrut(4));

        JTextArea txtSynopsis = new JTextArea(movie.getDescription());
        txtSynopsis.setFont(UIComponents.FONT_BODY);
        txtSynopsis.setForeground(UIComponents.COLOR_TEXT_MUTED);
        txtSynopsis.setLineWrap(true);
        txtSynopsis.setWrapStyleWord(true);
        txtSynopsis.setEditable(false);
        txtSynopsis.setOpaque(false);
        txtSynopsis.setBorder(null);
        txtSynopsis.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtSynopsis.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        contentPanel.add(txtSynopsis);
        contentPanel.add(Box.createVerticalStrut(12));

        // 6. Pilih Jadwal Tayang
        JLabel lblPilihJadwal = new JLabel("Pilih Jadwal Tayang:");
        lblPilihJadwal.setFont(UIComponents.FONT_BOLD_MD);
        lblPilihJadwal.setForeground(UIComponents.COLOR_TEXT_MAIN);
        lblPilihJadwal.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(lblPilihJadwal);
        contentPanel.add(Box.createVerticalStrut(4));

        List<Schedule> availableSchedules = controller.getSchedulesByMovie(movie.getId());
        JComboBox<Schedule> scheduleComboBox = new JComboBox<>();
        for (Schedule s : availableSchedules) {
            scheduleComboBox.addItem(s);
            if (selectedSchedule != null && s.getId() == selectedSchedule.getId()) {
                scheduleComboBox.setSelectedItem(s);
            }
        }
        scheduleComboBox.setFont(UIComponents.FONT_BODY);
        scheduleComboBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        scheduleComboBox.setPreferredSize(new Dimension(300, 40));
        scheduleComboBox.setMinimumSize(new Dimension(0, 40));
        scheduleComboBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(scheduleComboBox);
        contentPanel.add(Box.createVerticalStrut(16));

        // 7. Tombol Book Ticket
        JButton btnBookTicket = UIComponents.createBorderButton("Pilih Kursi");
        btnBookTicket.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnBookTicket.addActionListener(e -> {
            // Validasi jadwal terpilih sebelum meneruskan alur ke pemilihan kursi.
            Schedule selected = (Schedule) scheduleComboBox.getSelectedItem();
            if (selected == null) {
                JOptionPane.showMessageDialog(this, "Silakan pilih jadwal terlebih dahulu!");
                return;
            }
            navigator.showChooseSeatsView(movie, selected);
        });
        contentPanel.add(btnBookTicket);

        add(contentPanel);
    }
}
