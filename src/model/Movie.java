package model;

/** Model data film yang dipakai oleh katalog, formulir, dan kartu film. */
public class Movie {
    // Properti mengikuti kolom film; nilai selain posterColor dapat diperbarui oleh admin.
    private int id;
    private String title;
    private String genre;
    private String rating;
    private String duration;
    private String director;
    private String description;
    private double price;
    private String posterColor; // Hex color untuk placeholder poster

    public Movie(int id, String title, String description, double price) {
        this(id, title, "Action", "IMDb 8.0", "2h 15 min", "Director Name", description, price, "#3B4A6B");
    }

    public Movie(int id, String title, String genre, String rating, String duration, String director, String description, double price) {
        this(id, title, genre, rating, duration, director, description, price, "#3B4A6B");
    }

    public Movie(int id, String title, String genre, String rating, String duration, String director, String description, double price, String posterColor) {
        this.id = id;
        this.title = title;
        this.genre = (genre != null && !genre.isEmpty()) ? genre : "Action";
        this.rating = (rating != null && !rating.isEmpty()) ? rating : "IMDb 8.0";
        this.duration = (duration != null && !duration.isEmpty()) ? duration : "2h 15 min";
        this.director = (director != null && !director.isEmpty()) ? director : "Director Name";
        this.description = description;
        this.price = price;
        this.posterColor = (posterColor != null && !posterColor.isEmpty()) ? posterColor : "#3B4A6B";
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getGenre() { return genre; }
    public String getRating() { return rating; }
    public String getDuration() { return duration; }
    public String getDirector() { return director; }
    public String getDescription() { return description; }
    public double getPrice() { return price; }
    public String getPosterColor() { return posterColor; }

    /**
     * Mengubah hex color string (#RRGGBB) menjadi java.awt.Color.
     */
    public java.awt.Color getPosterColorObject() {
        try {
            return java.awt.Color.decode(posterColor);
        } catch (Exception e) {
            return new java.awt.Color(59, 74, 107);
        }
    }

    @Override
    public String toString() {
        return title + " (" + duration + ") - Rp " + String.format("%,.0f", price);
    }
}
