package controller;

import dao.ScheduleDAO;
import model.Schedule;
import model.ScheduleWithMovie;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Aturan bisnis jadwal, slot studio, dan pemeliharaan jadwal.
 */
public class ScheduleController {
    private static final List<LocalTime> STUDIO_SLOTS = Collections.unmodifiableList(Arrays.asList(
            LocalTime.of(10, 0), LocalTime.of(13, 30), LocalTime.of(17, 0), LocalTime.of(20, 30)));
    private final ScheduleDAO scheduleDAO;

    public ScheduleController() {
        this(new ScheduleDAO());
    }

    public ScheduleController(ScheduleDAO scheduleDAO) {
        this.scheduleDAO = scheduleDAO;
    }

    public List<Schedule> getSchedulesByMovie(int id) {
        return scheduleDAO.findByMovie(id);
    }

    /** Mengambil jadwal tanggal tersebut sekali, lalu mengelompokkannya untuk menghindari N+1 query. */
    public Map<Integer, List<Schedule>> getSchedulesByDateGroupedByMovie(LocalDate date) {
        return scheduleDAO.findByDateGroupedByMovie(date);
    }

    public List<ScheduleWithMovie> getSchedulesWithMovie() {
        cleanupExpiredSchedules();
        return scheduleDAO.findAllWithMovie();
    }

    public List<LocalTime> getStudioSlots() {
        return STUDIO_SLOTS;
    }

    public void addSchedule(int movieId, LocalDateTime time) {
        if (time == null || !STUDIO_SLOTS.contains(time.toLocalTime()))
            throw new IllegalArgumentException("Jam tayang harus 10.00, 13.30, 17.00, atau 20.30.");
        if (!scheduleDAO.insertIfAvailable(movieId, time))
            throw new IllegalArgumentException("Slot pukul " + time.toLocalTime() + " pada tanggal " + time.toLocalDate() + " sudah terisi.");
    }

    public void deleteSchedule(int id) {
        scheduleDAO.delete(id);
    }

    public void cleanupExpiredSchedules() {
        scheduleDAO.deleteExpired();
    }
}
