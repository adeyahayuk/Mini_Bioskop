package controller;

import dao.MovieDAO;
import model.Movie;

import java.util.List;

/**
 * Aturan bisnis dan validasi katalog film.
 */
public class MovieController {
    private final MovieDAO movieDAO;

    public MovieController() {
        this(new MovieDAO());
    }

    public MovieController(MovieDAO movieDAO) {
        this.movieDAO = movieDAO;
    }

    public List<Movie> getAllMovies() {
        return movieDAO.findAll();
    }

    public Movie getMovieById(int id) {
        return movieDAO.findById(id);
    }

    public void addMovie(Movie movie) {
        validate(movie);
        movieDAO.insert(movie);
    }

    public void updateMovie(Movie movie) {
        validate(movie);
        movieDAO.update(movie);
    }

    public Movie createMovie(int id, String title, String genre, String rating, String duration,
                             String director, String description, String price, String posterColor) {
        double parsedPrice;
        try {
            parsedPrice = Double.parseDouble(price.trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Harga harus berupa angka yang valid dan tidak negatif.");
        }
        Movie movie = new Movie(id, title, genre, rating, duration, director, description, parsedPrice, posterColor);
        validate(movie);
        return movie;
    }

    public void deleteMovie(int id) {
        movieDAO.delete(id);
    }

    private void validate(Movie movie) {
        if (movie == null || movie.getTitle() == null || movie.getTitle().trim().isEmpty())
            throw new IllegalArgumentException("Judul film wajib diisi.");
        if (!Double.isFinite(movie.getPrice()) || movie.getPrice() < 0)
            throw new IllegalArgumentException("Harga harus berupa angka yang valid dan tidak negatif.");
        if (movie.getPosterColor() == null || !movie.getPosterColor().matches("#[0-9a-fA-F]{6}"))
            throw new IllegalArgumentException("Warna poster harus menggunakan format #RRGGBB.");
    }
}
