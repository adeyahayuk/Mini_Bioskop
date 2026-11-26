package model;

/** Data jadwal tayang. */
public class Schedule {
    private final int id;
    private final int movieId;
    private final String showTime;

    public Schedule(int id, int movieId, String showTime) {
        this.id = id;
        this.movieId = movieId;
        this.showTime = showTime;
    }

    public int getId() { return id; }
    public int getMovieId() { return movieId; }
    public String getShowTime() { return showTime; }

}
