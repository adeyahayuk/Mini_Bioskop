package view.util;

import model.Schedule;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Format jadwal untuk label dan komponen antarmuka.
 */
public final class ScheduleFormatter {
    private static final DateTimeFormatter SQL = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("id-ID"));
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter TIME_12H = DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH);

    private ScheduleFormatter() {
    }

    public static LocalDateTime toDateTime(Schedule schedule) {
        String value = schedule.getShowTime();
        int fraction = value.indexOf('.');
        return LocalDateTime.parse(fraction < 0 ? value : value.substring(0, fraction), SQL);
    }

    public static String date(Schedule schedule) {
        return toDateTime(schedule).format(DATE);
    }

    public static String time(Schedule schedule) {
        return toDateTime(schedule).format(TIME);
    }

    public static String time12h(Schedule schedule) {
        return toDateTime(schedule).format(TIME_12H);
    }

    public static String relativeDay(Schedule schedule) {
        LocalDate date = toDateTime(schedule).toLocalDate(), today = LocalDate.now();
        if (date.equals(today)) return "Hari Ini";
        if (date.equals(today.plusDays(1))) return "Besok";
        if (date.equals(today.plusDays(2))) return "Lusa";
        return date.format(DATE);
    }

    public static String display(Schedule schedule) {
        return date(schedule) + " - " + time(schedule);
    }
}
