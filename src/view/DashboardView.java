package view;

import controller.MovieController;
import controller.ScheduleController;
import database.DataAccessException;
import model.Movie;
import model.Schedule;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import view.util.ScheduleFormatter;

/**
 * Halaman utama yang menampilkan film beserta jadwal pada tiga hari mendatang.
 */
public class DashboardView extends BaseView {
    // Controller memasok data, sedangkan navigator membuka rincian film yang dipilih.
    private MovieController movieController;
    private ScheduleController scheduleController;

    public DashboardView(MovieController movieController, ScheduleController scheduleController, ViewNavigator navigator) {
        super(navigator);
        this.movieController = movieController;
        this.scheduleController = scheduleController;
        init();
    }

    @Override
    protected String getTitle() {
        return "Mini Bioskop";
    }

    @Override
    protected void buildContent(JPanel contentPanel) {
        // 2. Subtitle Banner
        JPanel subHeader = new JPanel(new BorderLayout());
        subHeader.setBackground(UIComponents.COLOR_BG);
        subHeader.setBorder(BorderFactory.createEmptyBorder(0, 16, 8, 16));
        subHeader.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        subHeader.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSub = new JLabel("Daftar Film Segera Tayang");
        lblSub.setFont(UIComponents.FONT_SUBTITLE);
        lblSub.setForeground(UIComponents.COLOR_TEXT_MAIN);
        lblSub.setHorizontalAlignment(SwingConstants.LEFT);
        subHeader.setAlignmentX(Component.LEFT_ALIGNMENT);

        subHeader.add(lblSub, BorderLayout.WEST);
        contentPanel.add(subHeader);

        // Tanggal aktif selalu tersedia; tanggal lain mengikuti jadwal yang diatur admin.
        LocalDate today = LocalDate.now();
        LocalDate tomorrow = today.plusDays(1);
        LocalDate dayAfter = today.plusDays(2);
        DateTimeFormatter tabFmt = DateTimeFormatter.ofPattern("EEE, d MMM", Locale.forLanguageTag("id-ID"));

        List<LocalDate> dates = new ArrayList<>();
        dates.add(today);
        dates.add(tomorrow);
        dates.add(dayAfter);

        JPanel tabContainer = new CenteredTabPanel();
        tabContainer.setBackground(UIComponents.COLOR_BG);
        tabContainer.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        tabContainer.setPreferredSize(new Dimension(400, 50));
        tabContainer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        tabContainer.setAlignmentX(Component.CENTER_ALIGNMENT);

        List<JButton> tabs = new ArrayList<>();
        for (LocalDate date : dates) {
            String dayLabel;
            if (date.equals(today)) dayLabel = "Hari Ini";
            else if (date.equals(tomorrow)) dayLabel = "Besok";
            else if (date.equals(dayAfter)) dayLabel = "Lusa";
            else dayLabel = date.format(tabFmt);
            JButton dateTab = UIComponents.createPillButton(
                    "<html><center><b>" + dayLabel + "</b><br><small>" + date.format(tabFmt) + "</small></center></html>");
            dateTab.setPreferredSize(new Dimension(112, 42));
            tabs.add(dateTab);
            tabContainer.add(dateTab);
        }

        JPanel moviesContainer = new JPanel();
        moviesContainer.setLayout(new BoxLayout(moviesContainer, BoxLayout.Y_AXIS));
        moviesContainer.setBackground(UIComponents.COLOR_BG);
        moviesContainer.setBorder(BorderFactory.createEmptyBorder(4, 16, 20, 16));
        moviesContainer.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        moviesContainer.setAlignmentX(Component.LEFT_ALIGNMENT);

        Runnable renderMoviesForSelectedDate = () -> {
            // Tombol tanggal menentukan kueri dan isi daftar kartu film.
            LocalDate selectedDate = dates.get(0);
            for (int i = 0; i < tabs.size(); i++) {
                if (tabs.get(i).isSelected()) {
                    selectedDate = dates.get(i);
                    break;
                }
            }
            moviesContainer.removeAll();

            List<Movie> allMovies;
            Map<Integer, List<Schedule>> schedulesByMovie;
            try {
                allMovies = movieController.getAllMovies();
                schedulesByMovie = scheduleController.getSchedulesByDateGroupedByMovie(selectedDate);
            } catch (DataAccessException exception) {
                JOptionPane.showMessageDialog(this, exception.getMessage(), "Data tidak dapat dimuat", JOptionPane.ERROR_MESSAGE);
                return;
            }
            boolean hasAnyMovie = false;

            for (Movie movie : allMovies) {
                List<Schedule> schedules = schedulesByMovie.get(movie.getId());
                if (schedules == null || schedules.isEmpty()) continue;
                hasAnyMovie = true;

                JPanel movieCard = createDashboardMovieCard(movie, schedules);
                moviesContainer.add(movieCard);
                moviesContainer.add(Box.createVerticalStrut(12));
            }

            if (!hasAnyMovie) {
                // Tampilkan kondisi kosong secara eksplisit bila tidak ada jadwal pada tanggal itu.
                JPanel emptyPanel = new JPanel();
                emptyPanel.setBackground(UIComponents.COLOR_BG);
                emptyPanel.setBorder(BorderFactory.createEmptyBorder(40, 20, 40, 20));
                String emptyMessage = "Belum ada jadwal tayang untuk tanggal ini.";
                JLabel lblEmpty = new JLabel(emptyMessage, SwingConstants.CENTER);
                lblEmpty.setFont(UIComponents.FONT_BODY);
                lblEmpty.setForeground(UIComponents.COLOR_TEXT_MUTED);
                emptyPanel.add(lblEmpty);
                moviesContainer.add(emptyPanel);
            }

            moviesContainer.revalidate();
            moviesContainer.repaint();
        };

        for (JButton tab : tabs) {
            tab.setFocusPainted(false);
            tab.setCursor(new Cursor(Cursor.HAND_CURSOR));

            tab.addActionListener(e -> {
                for (JButton t : tabs) {
                    t.setSelected(false);
                    t.setBackground(UIComponents.COLOR_CARD_GRAY);
                    t.setForeground(UIComponents.COLOR_TEXT_MAIN);
                }
                tab.setSelected(true);
                tab.setBackground(UIComponents.COLOR_DARK_BTN);
                tab.setForeground(Color.WHITE);
                renderMoviesForSelectedDate.run();
            });
        }

        tabs.get(0).setSelected(true);
        tabs.get(0).setBackground(UIComponents.COLOR_DARK_BTN);
        tabs.get(0).setForeground(Color.WHITE);

        JScrollPane dateScroll = new JScrollPane(tabContainer);
        dateScroll.setBorder(null);
        dateScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        dateScroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
        dateScroll.setPreferredSize(new Dimension(400, 58));
        dateScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        dateScroll.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(dateScroll);
        contentPanel.add(moviesContainer);

        renderMoviesForSelectedDate.run();
    }

    private static class CenteredTabPanel extends JPanel implements Scrollable {
        CenteredTabPanel() {
            super(new FlowLayout(FlowLayout.CENTER, 8, 0));
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return new Dimension(400, 50);
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return Math.max(visibleRect.width - 16, 16);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return true;
        }
    }

    private JPanel createDashboardMovieCard(Movie movie, List<Schedule> schedules) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.setColor(UIComponents.COLOR_BORDER);
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setLayout(new BorderLayout(12, 0));
        card.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel posterSlot = new JPanel(new BorderLayout());
        posterSlot.setOpaque(false);
        posterSlot.add(UIComponents.createMoviePosterThumbnail(movie), BorderLayout.NORTH);
        card.add(posterSlot, BorderLayout.WEST);
        JPanel details = new JPanel();
        details.setOpaque(false);
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        details.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        details.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(details, BorderLayout.CENTER);

        // Baris Atas: Judul Film & Harga
        JPanel titleRow = new JPanel();
        titleRow.setLayout(new BoxLayout(titleRow, BoxLayout.Y_AXIS));
        titleRow.setOpaque(false);
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblTitle = new JLabel("<html><div style='width:145px'>" + movie.getTitle() + "</div></html>");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(UIComponents.COLOR_TEXT_MAIN);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblPrice = new JLabel("Rp " + String.format("%,.0f", movie.getPrice()));
        lblPrice.setFont(UIComponents.FONT_BOLD_MD);
        lblPrice.setForeground(UIComponents.COLOR_SUCCESS);
        lblPrice.setAlignmentX(Component.LEFT_ALIGNMENT);

        titleRow.add(lblTitle);
        titleRow.add(lblPrice);
        details.add(titleRow);
        details.add(Box.createVerticalStrut(6));

        // Badges: Genre, Rating, Durasi
        JPanel badgesRow = new JPanel(new GridLayout(0, 1, 0, 4));
        badgesRow.setOpaque(false);
        badgesRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel genreBadge = UIComponents.createBadge(movie.getGenre());
        JLabel ratingBadge = UIComponents.createBadge(movie.getRating());
        JLabel durationBadge = UIComponents.createBadge(movie.getDuration());
        genreBadge.setHorizontalAlignment(SwingConstants.LEFT);
        ratingBadge.setHorizontalAlignment(SwingConstants.LEFT);
        durationBadge.setHorizontalAlignment(SwingConstants.LEFT);
        badgesRow.add(genreBadge);
        badgesRow.add(ratingBadge);
        badgesRow.add(durationBadge);
        details.add(badgesRow);
        details.add(Box.createVerticalStrut(8));

        // Jam Tayang Hari Ini / Tanggal Tersebut
        JLabel lblJam = new JLabel("Jam Tayang Tersedia:");
        lblJam.setFont(UIComponents.FONT_SMALL);
        lblJam.setForeground(UIComponents.COLOR_TEXT_MUTED);
        lblJam.setAlignmentX(Component.LEFT_ALIGNMENT);
        details.add(lblJam);
        details.add(Box.createVerticalStrut(4));

        JPanel timesRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        timesRow.setOpaque(false);
        timesRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        for (Schedule s : schedules) {
            JButton btnTime = UIComponents.createPillButton(ScheduleFormatter.time(s));
            btnTime.setFont(new Font("Segoe UI", Font.BOLD, 12));
            btnTime.setForeground(UIComponents.COLOR_DARK_BTN);
            btnTime.setBackground(UIComponents.COLOR_CARD_GRAY);
            btnTime.setPreferredSize(new Dimension(68, 32));

            btnTime.addActionListener(e -> {
                navigator.showMovieDetailView(movie, s);
            });
            timesRow.add(btnTime);
        }
        details.add(timesRow);
        details.add(Box.createVerticalStrut(8));

        // Tombol Lihat Detail & Pesan
        JButton btnDetail = UIComponents.createBorderButton("Lihat Rincian & Pesan Tiket");
        btnDetail.setPreferredSize(new Dimension(0, 36));
        btnDetail.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnDetail.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnDetail.addActionListener(e -> {
            navigator.showMovieDetailView(movie, schedules.get(0));
        });
        details.add(btnDetail);

        return card;
    }
}
