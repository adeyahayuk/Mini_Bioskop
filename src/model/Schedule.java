package model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** Model jadwal tayang beserta utilitas format waktu untuk tampilan aplikasi. */
public class Schedule {
    // Waktu disimpan dalam format SQL lalu diubah ke format lokal saat ditampilkan.
    public static final List<LocalTime> STUDIO_SLOTS = Collections.unmodifiableList(Arrays.asList(
            LocalTime.of(10, 0), LocalTime.of(13, 30), LocalTime.of(17, 0), LocalTime.of(20, 30)));

    private int id;
    private int movieId;
    private String showTime;

    private static final DateTimeFormatter SQL_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DISPLAY_DATE_FMT = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("id-ID"));
    private static final DateTimeFormatter DISPLAY_TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DISPLAY_TIME_12H = DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH);

    public Schedule(int id, int movieId, String showTime) {
        this.id = id;
        this.movieId = movieId;
        this.showTime = showTime;
    }

    public int getId() { return id; }
    public int getMovieId() { return movieId; }
    public String getShowTime() { return showTime; }

    public LocalDateTime getLocalDateTime() {
        try {
            // MySQL dapat menyertakan pecahan detik; buang bagian itu sebelum parsing.
            String cleanTime = showTime;
            if (cleanTime.contains(".")) {
                cleanTime = cleanTime.substring(0, cleanTime.indexOf("."));
            }
            return LocalDateTime.parse(cleanTime, SQL_FMT);
        } catch (Exception e) {
            // Nilai cadangan mencegah tampilan gagal total bila data waktu tidak valid.
            return LocalDateTime.now();
        }
    }

    public LocalDate getLocalDate() {
        return getLocalDateTime().toLocalDate();
    }

    public String getFormattedDate() {
        return getLocalDateTime().format(DISPLAY_DATE_FMT);
    }

    public String getFormattedTime() {
        return getLocalDateTime().format(DISPLAY_TIME_FMT);
    }

    public String getFormattedTime12h() {
        return getLocalDateTime().format(DISPLAY_TIME_12H);
    }

    public String getRelativeDayLabel() {
        LocalDate today = LocalDate.now();
        LocalDate scheduleDate = getLocalDate();
        if (scheduleDate.isEqual(today)) {
            return "Hari Ini";
        } else if (scheduleDate.isEqual(today.plusDays(1))) {
            return "Besok";
        } else if (scheduleDate.isEqual(today.plusDays(2))) {
            return "Lusa";
        } else {
            return getFormattedDate();
        }
    }

    @Override
    public String toString() {
        return getFormattedDate() + " - " + getFormattedTime();
    }
}
