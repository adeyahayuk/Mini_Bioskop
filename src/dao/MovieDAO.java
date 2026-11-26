package dao;

import database.DataAccessException;
import database.Database;
import model.Movie;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Seluruh query dan pemetaan data film.
 */
public class MovieDAO {
    private static final String COLUMNS = "id,title,genre,rating,duration,director,description,price,poster_color";

    public List<Movie> findAll() {
        List<Movie> movies = new ArrayList<>();
        try (Connection c = Database.getConnection(); PreparedStatement s = c.prepareStatement("SELECT " + COLUMNS + " FROM movies ORDER BY title"); ResultSet r = s.executeQuery()) {
            while (r.next()) movies.add(mapMovie(r));
            return movies;
        } catch (SQLException e) {
            throw new DataAccessException("Daftar film tidak dapat dimuat.", e);
        }
    }

    public Movie findById(int id) {
        try (Connection c = Database.getConnection(); PreparedStatement s = c.prepareStatement("SELECT " + COLUMNS + " FROM movies WHERE id=?")) {
            s.setInt(1, id);
            try (ResultSet r = s.executeQuery()) {
                return r.next() ? mapMovie(r) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Film tidak dapat dimuat.", e);
        }
    }

    public void insert(Movie movie) {
        save(movie, false);
    }

    public void update(Movie movie) {
        save(movie, true);
    }

    private void save(Movie m, boolean update) {
        String sql = update ? "UPDATE movies SET title=?,genre=?,rating=?,duration=?,director=?,description=?,price=?,poster_color=? WHERE id=?" :
                "INSERT INTO movies (title,genre,rating,duration,director,description,price,poster_color) VALUES (?,?,?,?,?,?,?,?)";
        try (Connection c = Database.getConnection(); PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, m.getTitle());
            s.setString(2, m.getGenre());
            s.setString(3, m.getRating());
            s.setString(4, m.getDuration());
            s.setString(5, m.getDirector());
            s.setString(6, m.getDescription());
            s.setDouble(7, m.getPrice());
            s.setString(8, m.getPosterColor());
            if (update) s.setInt(9, m.getId());
            s.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Data film tidak dapat disimpan.", e);
        }
    }

    public void delete(int id) {
        try (Connection c = Database.getConnection(); PreparedStatement s = c.prepareStatement("DELETE FROM movies WHERE id=?")) {
            s.setInt(1, id);
            s.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Film tidak dapat dihapus.", e);
        }
    }

    private Movie mapMovie(ResultSet r) throws SQLException {
        return new Movie(r.getInt("id"), r.getString("title"), r.getString("genre"), r.getString("rating"), r.getString("duration"),
                r.getString("director"), r.getString("description"), r.getDouble("price"), r.getString("poster_color"));
    }
}
