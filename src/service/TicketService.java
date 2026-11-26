package service;

import model.Movie;
import model.Schedule;
import view.util.ScheduleFormatter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * Membuat salinan teks e-ticket di luar komponen antarmuka.
 */
public class TicketService {
    public Path writeTicket(String bookingCode, String customerName, Movie movie, Schedule schedule, List<Integer> seats) throws IOException {
        String seatNumbers = seats.toString().replace("[", "").replace("]", "");
        String content = "=========================================\n" +
                "           E-TICKET BIOSKOP MINI         \n" +
                "=========================================\n" +
                "Booking Code   : " + bookingCode + "\n" +
                "Nama Pemesan   : " + customerName + "\n" +
                "Judul Film     : " + movie.getTitle() + "\n" +
                "Jadwal Tayang  : " + ScheduleFormatter.date(schedule) + " - " + ScheduleFormatter.time12h(schedule) + "\n" +
                "Jumlah Kursi   : " + seats.size() + "\n" +
                "Nomor Kursi    : " + seatNumbers + "\n" +
                "Status Bayar   : BERHASIL (LUNAS via QRIS)\n" +
                "=========================================\n" +
                "Tunjukkan file ini saat memasuki studio.\n";
        Path file = Paths.get("ETicket_" + bookingCode + ".txt");
        Files.write(file, content.getBytes(StandardCharsets.UTF_8));
        return file.toAbsolutePath();
    }
}
