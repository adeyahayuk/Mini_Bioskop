package view.admin;

import controller.BookingController;
import controller.MovieController;
import controller.ScheduleController;
import database.DataAccessException;
import model.Admin;
import model.BookingSummary;
import model.Movie;
import model.Schedule;
import model.ScheduleWithMovie;
import view.util.ScheduleFormatter;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/** Jendela admin untuk mengelola film, jadwal, kursi terpesan, dan pemesanan. */
public class AdminDashboardFrame extends JFrame {
    // Semua tabel memakai model lokal; isinya dimuat ulang dari controller setelah perubahan.
    private static final DateTimeFormatter INPUT_DATE = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final Font FONT_CONTROL = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 14);

    private final Admin admin;
    private final MovieController movieController = new MovieController();
    private final ScheduleController scheduleController = new ScheduleController();
    private final BookingController bookingController = new BookingController();
    private final JTable movieTable = createTable();
    private final JTable scheduleTable = createTable();
    private final JTable seatTable = createTable();
    private final JTable bookingTable = createTable();
    private final JComboBox<Movie> movieSelector = new JComboBox<>();
    private final JComboBox<ScheduleWithMovie> seatScheduleSelector = new JComboBox<>();
    private final DefaultTableModel movieModel = tableModel("ID", "Judul", "Genre", "Rating", "Durasi", "Sutradara", "Harga", "Warna Poster");
    private final DefaultTableModel scheduleModel = tableModel("ID", "Film", "Tanggal", "Jam");
    private final DefaultTableModel seatModel = tableModel("Kursi", "Status");
    private final DefaultTableModel bookingModel = tableModel("ID", "Kode", "Pemesan", "Email", "Telepon", "Film", "Waktu Tayang", "Total", "Waktu Pesan");
    private List<Movie> movies = new ArrayList<>();
    private List<ScheduleWithMovie> schedules = new ArrayList<>();
    private List<BookingSummary> bookings = new ArrayList<>();

    public AdminDashboardFrame(Admin admin) {
        this.admin = admin;
        setTitle("Mini Bioskop - Admin");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1240, 800);
        setMinimumSize(new Dimension(1024, 680));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        add(createHeader(), BorderLayout.NORTH);
        add(createTabs(), BorderLayout.CENTER);
        refreshAll();
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));
        header.setBackground(new Color(35, 44, 60));

        JLabel title = new JLabel("Dashboard Admin");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        JLabel signedIn = new JLabel("Masuk sebagai " + admin.getUsername());
        signedIn.setFont(FONT_CONTROL);
        signedIn.setForeground(new Color(220, 225, 233));

        JButton logout = new JButton("Keluar");
        styleButton(logout);
        logout.addActionListener(event -> {
            dispose();
            new AdminLoginFrame().setVisible(true);
        });
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        right.setOpaque(false);
        right.add(signedIn);
        right.add(logout);

        header.add(title, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JTabbedPane createTabs() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        tabs.addTab("Film", createMoviesPanel());
        tabs.addTab("Jadwal", createSchedulesPanel());
        tabs.addTab("Kursi", createSeatsPanel());
        tabs.addTab("Pemesanan", createBookingsPanel());
        return tabs;
    }

    private JPanel createMoviesPanel() {
        JPanel panel = createPagePanel();
        panel.add(new JScrollPane(movieTable), BorderLayout.CENTER);

        JButton add = new JButton("Tambah Film");
        styleButton(add);
        add.addActionListener(event -> showMovieDialog(null));
        JButton edit = new JButton("Ubah Film");
        styleButton(edit);
        edit.addActionListener(event -> {
            Movie selected = selectedMovie();
            if (selected != null) showMovieDialog(selected);
        });
        JButton delete = new JButton("Hapus Film");
        styleButton(delete);
        delete.addActionListener(event -> deleteSelectedMovie());
        JButton refresh = new JButton("Muat Ulang");
        styleButton(refresh);
        refresh.addActionListener(event -> refreshMovies());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        actions.add(add);
        actions.add(edit);
        actions.add(delete);
        actions.add(refresh);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createSchedulesPanel() {
        JPanel panel = createPagePanel();
        panel.add(new JScrollPane(scheduleTable), BorderLayout.CENTER);

        JPanel actions = new JPanel();
        actions.setLayout(new BoxLayout(actions, BoxLayout.Y_AXIS));
        JPanel inputRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        JLabel movieLabel = new JLabel("Film:");
        movieLabel.setFont(FONT_CONTROL);
        inputRow.add(movieLabel);
        movieSelector.setFont(FONT_CONTROL);
        movieSelector.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Movie) setText(((Movie) value).getTitle());
                return this;
            }
        });
        movieSelector.setPreferredSize(new Dimension(250, 38));
        inputRow.add(movieSelector);
        JLabel dateLabel = new JLabel("Tanggal (yyyy-MM-dd):");
        dateLabel.setFont(FONT_CONTROL);
        inputRow.add(dateLabel);
        JTextField dateField = new JTextField(10);
        dateField.setFont(FONT_CONTROL);
        dateField.setPreferredSize(new Dimension(130, 38));
        dateField.setText(LocalDate.now().format(INPUT_DATE));
        inputRow.add(dateField);
        JLabel timeLabel = new JLabel("Jam:");
        timeLabel.setFont(FONT_CONTROL);
        inputRow.add(timeLabel);
        JComboBox<LocalTime> timeSelector = new JComboBox<>(scheduleController.getStudioSlots().toArray(new LocalTime[0]));
        timeSelector.setFont(FONT_CONTROL);
        timeSelector.setPreferredSize(new Dimension(110, 38));
        inputRow.add(timeSelector);
        actions.add(inputRow);

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        JButton add = new JButton("Tambah Jadwal");
        styleButton(add);
        add.addActionListener(event -> addSchedule(dateField, timeSelector));
        buttonRow.add(add);
        JButton delete = new JButton("Hapus Jadwal Terpilih");
        styleButton(delete);
        delete.addActionListener(event -> deleteSelectedSchedule());
        buttonRow.add(delete);
        JButton refresh = new JButton("Muat Ulang");
        styleButton(refresh);
        refresh.addActionListener(event -> refreshSchedules());
        buttonRow.add(refresh);
        actions.add(buttonRow);

        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createSeatsPanel() {
        JPanel panel = createPagePanel();
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        JLabel scheduleLabel = new JLabel("Jadwal:");
        scheduleLabel.setFont(FONT_CONTROL);
        top.add(scheduleLabel);
        seatScheduleSelector.setFont(FONT_CONTROL);
        seatScheduleSelector.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof ScheduleWithMovie) {
                    ScheduleWithMovie item=(ScheduleWithMovie)value;
                    setText(item.getMovieTitle()+" — "+ScheduleFormatter.display(item.getSchedule()));
                }
                return this;
            }
        });
        seatScheduleSelector.setPreferredSize(new Dimension(480, 38));
        top.add(seatScheduleSelector);
        JButton load = new JButton("Tampilkan Kursi");
        styleButton(load);
        load.addActionListener(event -> refreshSeats());
        top.add(load);
        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(seatTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createBookingsPanel() {
        JPanel panel = createPagePanel();
        panel.add(new JScrollPane(bookingTable), BorderLayout.CENTER);
        JButton delete = new JButton("Hapus Pemesanan Terpilih");
        styleButton(delete);
        delete.addActionListener(event -> deleteSelectedBooking());
        JButton refresh = new JButton("Muat Ulang");
        styleButton(refresh);
        refresh.addActionListener(event -> refreshBookings());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        actions.add(delete);
        actions.add(refresh);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createPagePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        return panel;
    }

    private void refreshAll() {
        // Muat setiap daftar agar tab konsisten dengan keadaan database saat dashboard dibuka.
        refreshMovies();
        refreshSchedules();
        refreshBookings();
        refreshSeats();
    }

    private void refreshMovies() {
        try {
            movies = movieController.getAllMovies();
            movieModel.setRowCount(0);
            movieSelector.removeAllItems();
            for (Movie movie : movies) {
                movieModel.addRow(new Object[]{movie.getId(), movie.getTitle(), movie.getGenre(),
                        movie.getRating(), movie.getDuration(), movie.getDirector(),
                        String.format("Rp %,.0f", movie.getPrice()), movie.getPosterColor()});
                movieSelector.addItem(movie);
            }
        } catch (DataAccessException exception) {
            showDatabaseError(exception);
        }
    }

    private void refreshSchedules() {
        try {
            schedules = scheduleController.getSchedulesWithMovie();
            scheduleModel.setRowCount(0);
            ScheduleWithMovie previousSelection = (ScheduleWithMovie) seatScheduleSelector.getSelectedItem();
            // Pertahankan pilihan jadwal jika masih ada setelah daftar disegarkan.
            seatScheduleSelector.removeAllItems();
            for (ScheduleWithMovie item : schedules) {
                Schedule schedule = item.getSchedule();
                scheduleModel.addRow(new Object[]{schedule.getId(), item.getMovieTitle(),
                        ScheduleFormatter.date(schedule), ScheduleFormatter.time(schedule)});
                seatScheduleSelector.addItem(item);
            }
            if (previousSelection != null) {
                for (int i = 0; i < seatScheduleSelector.getItemCount(); i++) {
                    if (seatScheduleSelector.getItemAt(i).getSchedule().getId()
                            == previousSelection.getSchedule().getId()) {
                        seatScheduleSelector.setSelectedIndex(i);
                        break;
                    }
                }
            }
            refreshSeats();
        } catch (DataAccessException exception) {
            showDatabaseError(exception);
        }
    }

    private void refreshSeats() {
        seatModel.setRowCount(0);
        ScheduleWithMovie selected = (ScheduleWithMovie) seatScheduleSelector.getSelectedItem();
        if (selected == null) return;
        try {
            List<Integer> booked = bookingController.getBookedSeats(selected.getSchedule().getId());
            for (int seat = 1; seat <= BookingController.SEAT_COUNT; seat++) {
                seatModel.addRow(new Object[]{seat, booked.contains(seat) ? "Terisi" : "Tersedia"});
            }
        } catch (DataAccessException exception) {
            showDatabaseError(exception);
        }
    }

    private void refreshBookings() {
        try {
            bookings = bookingController.getBookings();
            bookingModel.setRowCount(0);
            for (BookingSummary booking : bookings) {
                bookingModel.addRow(new Object[]{booking.getId(), booking.getBookingCode(),
                        booking.getCustomerName(), booking.getEmail(), booking.getPhone(),
                        booking.getMovieTitle(), booking.getShowTime(),
                        String.format("Rp %,.0f", booking.getTotalPrice()), booking.getBookingDate()});
            }
        } catch (DataAccessException exception) {
            showDatabaseError(exception);
        }
    }

    private Movie selectedMovie() {
        int row = movieTable.getSelectedRow();
        if (row < 0) {
            showWarning("Pilih film terlebih dahulu.");
            return null;
        }
        int id = (Integer) movieModel.getValueAt(movieTable.convertRowIndexToModel(row), 0);
        // Tabel dapat diurutkan; cari kembali objek berdasarkan ID, bukan indeks baris.
        for (Movie movie : movies) {
            if (movie.getId() == id) return movie;
        }
        showWarning("Data film terpilih tidak ditemukan. Muat ulang daftar.");
        return null;
    }

    private void showMovieDialog(Movie initial) {
        // Dialog yang sama dipakai untuk tambah dan ubah; data awal kosong atau dari film terpilih.
        JTextField title = new JTextField(initial == null ? "" : initial.getTitle(), 28);
        JTextField genre = new JTextField(initial == null ? "" : initial.getGenre(), 28);
        JTextField rating = new JTextField(initial == null ? "" : initial.getRating(), 28);
        JTextField duration = new JTextField(initial == null ? "" : initial.getDuration(), 28);
        JTextField director = new JTextField(initial == null ? "" : initial.getDirector(), 28);
        JTextField price = new JTextField(initial == null ? "" : String.valueOf(initial.getPrice()), 28);
        JTextField color = new JTextField(initial == null ? "#3B4A6B" : initial.getPosterColor(), 28);
        JTextArea description = new JTextArea(initial == null ? "" : initial.getDescription(), 4, 28);
        for (JTextField field : new JTextField[]{title, genre, rating, duration, director, price, color}) {
            field.setFont(FONT_CONTROL);
            field.setPreferredSize(new Dimension(field.getPreferredSize().width, 36));
        }
        description.setFont(FONT_CONTROL);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);

        JPanel form = new JPanel(new GridBagLayout());
        addFormRow(form, 0, "Judul*", title);
        addFormRow(form, 1, "Genre", genre);
        addFormRow(form, 2, "Rating", rating);
        addFormRow(form, 3, "Durasi", duration);
        addFormRow(form, 4, "Sutradara", director);
        addFormRow(form, 5, "Harga*", price);
        addFormRow(form, 6, "Warna poster (#RRGGBB)", color);
        addFormRow(form, 7, "Deskripsi", new JScrollPane(description));
        JScrollPane formScroll = new JScrollPane(form);
        formScroll.setPreferredSize(new Dimension(500, 440));

        String dialogTitle = initial == null ? "Tambah Film" : "Ubah Film";
        int answer = JOptionPane.showConfirmDialog(this, formScroll, dialogTitle,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) return;

        try {
            Movie movie = movieController.createMovie(initial == null ? 0 : initial.getId(), title.getText().trim(),
                    genre.getText().trim(), rating.getText().trim(), duration.getText().trim(),
                    director.getText().trim(), description.getText().trim(), price.getText().trim(), color.getText().trim());
            if (initial == null) movieController.addMovie(movie);
            else movieController.updateMovie(movie);
            refreshMovies();
        } catch (IllegalArgumentException exception) {
            showWarning(exception.getMessage());
        } catch (DataAccessException exception) {
            showDatabaseError(exception);
        }
    }

    private void addFormRow(JPanel form, int row, String label, Component field) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = row;
        gbc.insets = new Insets(5, 6, 5, 10);
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.gridx = 0;
        JLabel fieldLabel = new JLabel(label);
        fieldLabel.setFont(FONT_CONTROL);
        form.add(fieldLabel, gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        form.add(field, gbc);
    }

    private void deleteSelectedMovie() {
        Movie movie = selectedMovie();
        if (movie == null) return;
        int answer = JOptionPane.showConfirmDialog(this,
                "Hapus film \"" + movie.getTitle() + "\"? Jadwal terkait dapat ikut terhapus sesuai aturan database.",
                "Konfirmasi Hapus Film", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) return;
        try {
            movieController.deleteMovie(movie.getId());
            refreshMovies();
            refreshSchedules();
            refreshBookings();
        } catch (DataAccessException exception) {
            showDatabaseError(exception);
        }
    }

    private void addSchedule(JTextField dateField, JComboBox<LocalTime> timeSelector) {
        Movie movie = (Movie) movieSelector.getSelectedItem();
        if (movie == null) {
            showWarning("Tambahkan film sebelum membuat jadwal.");
            return;
        }
        try {
            LocalDate date = LocalDate.parse(dateField.getText().trim(), INPUT_DATE);
            LocalTime time = (LocalTime) timeSelector.getSelectedItem();
            if (time == null) {
                showWarning("Pilih jam tayang.");
                return;
            }
            LocalDateTime showTime = LocalDateTime.of(date, time);
            scheduleController.addSchedule(movie.getId(), showTime);
            refreshSchedules();
        } catch (DateTimeParseException exception) {
            showWarning("Format tanggal harus yyyy-MM-dd, contoh: 2026-11-12.");
        } catch (IllegalArgumentException exception) {
            showWarning(exception.getMessage());
        } catch (DataAccessException exception) {
            showDatabaseError(exception);
        }
    }

    private void deleteSelectedSchedule() {
        int row = scheduleTable.getSelectedRow();
        if (row < 0) {
            showWarning("Pilih jadwal yang akan dihapus.");
            return;
        }
        int modelRow = scheduleTable.convertRowIndexToModel(row);
        int id = (Integer) scheduleModel.getValueAt(modelRow, 0);
        int answer = JOptionPane.showConfirmDialog(this,
                "Hapus jadwal terpilih? Pemesanan terkait dapat ikut terhapus sesuai aturan database.",
                "Konfirmasi Hapus Jadwal", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) return;
        try {
            scheduleController.deleteSchedule(id);
            refreshSchedules();
            refreshBookings();
        } catch (DataAccessException exception) {
            showDatabaseError(exception);
        }
    }

    private void deleteSelectedBooking() {
        int row = bookingTable.getSelectedRow();
        if (row < 0) {
            showWarning("Pilih pemesanan yang akan dihapus.");
            return;
        }
        int modelRow = bookingTable.convertRowIndexToModel(row);
        int id = (Integer) bookingModel.getValueAt(modelRow, 0);
        String code = String.valueOf(bookingModel.getValueAt(modelRow, 1));
        int answer = JOptionPane.showConfirmDialog(this,
                "Hapus pemesanan " + code + " dan bebaskan kursi terkait?",
                "Konfirmasi Hapus Pemesanan", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) return;
        try {
            // Controller menghapus pemesanan beserta kursinya; segarkan kedua tampilan terdampak.
            bookingController.deleteBooking(id);
            refreshBookings();
            refreshSeats();
        } catch (DataAccessException exception) {
            showDatabaseError(exception);
        }
    }

    private void showDatabaseError(DataAccessException exception) {
        JOptionPane.showMessageDialog(this, "Operasi database gagal:\n" + exception.getMessage(),
                "Kesalahan database", JOptionPane.ERROR_MESSAGE);
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Perhatian", JOptionPane.WARNING_MESSAGE);
    }

    private static JTable createTable() {
        JTable table = new JTable();
        table.setFont(FONT_CONTROL);
        table.setRowHeight(34);
        table.setIntercellSpacing(new Dimension(8, 4));
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setFont(FONT_BUTTON);
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));
        return table;
    }

    private static void styleButton(JButton button) {
        button.setFont(FONT_BUTTON);
        Dimension preferred = button.getPreferredSize();
        button.setPreferredSize(new Dimension(Math.max(preferred.width + 20, 130), 42));
    }

    private static DefaultTableModel tableModel(String... columns) {
        // Data diubah melalui tombol aksi, bukan dengan mengedit sel tabel langsung.
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    {
        // Pasangkan tabel dengan modelnya dan perbarui kursi saat jadwal pilihan berubah.
        movieTable.setModel(movieModel);
        scheduleTable.setModel(scheduleModel);
        seatTable.setModel(seatModel);
        bookingTable.setModel(bookingModel);
        seatScheduleSelector.addActionListener(event -> refreshSeats());
    }
}
