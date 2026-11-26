package dao;

import database.DataAccessException;
import database.Database;
import model.Schedule;
import model.ScheduleWithMovie;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Query dan mapping jadwal tayang.
 */
public class ScheduleDAO {
    public List<Schedule> findByMovie(int id) {
        return query("SELECT id,movie_id,show_time FROM schedules WHERE movie_id=? AND show_time>=NOW() ORDER BY show_time", id, null);
    }

    public List<Schedule> findByDate(LocalDate date) {
        return query("SELECT id,movie_id,show_time FROM schedules WHERE DATE(show_time)=? AND show_time>=NOW() ORDER BY show_time", null, date);
    }

    private List<Schedule> query(String sql, Integer movieId, LocalDate date) {
        List<Schedule> rows = new ArrayList<>();
        try (Connection c = Database.getConnection(); PreparedStatement s = c.prepareStatement(sql)) {
            if (movieId != null) s.setInt(1, movieId);
            if (date != null) s.setString(1, date.toString());
            try (ResultSet r = s.executeQuery()) {
                while (r.next()) rows.add(mapSchedule(r));
            }
            return rows;
        } catch (SQLException e) {
            throw new DataAccessException("Jadwal tidak dapat dimuat.", e);
        }
    }

    public Map<Integer, List<Schedule>> findByDateGroupedByMovie(LocalDate date) {
        Map<Integer, List<Schedule>> rows = new LinkedHashMap<>();
        for (Schedule s : findByDate(date)) rows.computeIfAbsent(s.getMovieId(), key -> new ArrayList<>()).add(s);
        return rows;
    }

    public List<ScheduleWithMovie> findAllWithMovie() {
        List<ScheduleWithMovie> rows = new ArrayList<>();
        String sql = "SELECT s.id,s.movie_id,s.show_time,m.title FROM schedules s LEFT JOIN movies m ON m.id=s.movie_id ORDER BY s.show_time";
        try (Connection c = Database.getConnection(); PreparedStatement s = c.prepareStatement(sql); ResultSet r = s.executeQuery()) {
            while (r.next()) rows.add(new ScheduleWithMovie(mapSchedule(r), r.getString("title")));
            return rows;
        } catch (SQLException e) {
            throw new DataAccessException("Daftar jadwal tidak dapat dimuat.", e);
        }
    }

    public boolean insertIfAvailable(int movieId, LocalDateTime time) {
        try (Connection c = Database.getConnection()) {
            boolean previous = c.getAutoCommit();
            c.setAutoCommit(false);
            // Kunci rentang waktu selama pemeriksaan dan insert agar dua admin tidak mengisi slot bersamaan.
            try (PreparedStatement check = c.prepareStatement("SELECT id FROM schedules WHERE show_time>=? AND show_time<? LIMIT 1 FOR UPDATE")) {
                check.setTimestamp(1, Timestamp.valueOf(time));
                check.setTimestamp(2, Timestamp.valueOf(time.plusMinutes(1)));
                try (ResultSet result = check.executeQuery()) {
                    if (result.next()) {
                        c.rollback();
                        return false;
                    }
                }
                try (PreparedStatement insert = c.prepareStatement("INSERT INTO schedules (movie_id,show_time) VALUES (?,?)")) {
                    insert.setInt(1, movieId);
                    insert.setTimestamp(2, Timestamp.valueOf(time));
                    insert.executeUpdate();
                }
                c.commit();
                return true;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(previous);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Jadwal tidak dapat disimpan.", e);
        }
    }

    public void delete(int id) {
        try (Connection c = Database.getConnection(); PreparedStatement s = c.prepareStatement("DELETE FROM schedules WHERE id=?")) {
            s.setInt(1, id);
            s.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Jadwal tidak dapat dihapus.", e);
        }
    }

    public void deleteExpired() {
        try (Connection c = Database.getConnection()) {
            boolean previous = c.getAutoCommit();
            c.setAutoCommit(false);
            try (Statement s = c.createStatement()) {
                s.executeUpdate("DELETE bs FROM booking_seats bs JOIN bookings b ON b.id=bs.booking_id JOIN schedules sc ON sc.id=b.schedule_id WHERE sc.show_time < DATE_SUB(NOW(), INTERVAL 2 DAY)");
                s.executeUpdate("DELETE b FROM bookings b JOIN schedules sc ON sc.id=b.schedule_id WHERE sc.show_time < DATE_SUB(NOW(), INTERVAL 2 DAY)");
                s.executeUpdate("DELETE FROM schedules WHERE show_time < DATE_SUB(NOW(), INTERVAL 2 DAY)");
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(previous);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Pembersihan jadwal kedaluwarsa gagal.", e);
        }
    }

    private Schedule mapSchedule(ResultSet r) throws SQLException {
        return new Schedule(r.getInt("id"), r.getInt("movie_id"), r.getString("show_time"));
    }
}
