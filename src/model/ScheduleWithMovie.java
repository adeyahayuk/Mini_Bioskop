package model;

/**
 * Jadwal dan judul film untuk daftar administrasi.
 */
public class ScheduleWithMovie {
    private final Schedule schedule;
    private final String movieTitle;

    public ScheduleWithMovie(Schedule schedule, String movieTitle) {
        this.schedule = schedule;
        this.movieTitle = movieTitle == null ? "(film dihapus)" : movieTitle;
    }

    public Schedule getSchedule() {
        return schedule;
    }

    public String getMovieTitle() {
        return movieTitle;
    }
}
