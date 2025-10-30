package app;

import java.util.*;
import java.io.*;
import java.nio.file.*;

public class ReservationManager {
    private List<Reservation> reservations = new ArrayList<>();
    private Path csvPath;

    public ReservationManager(String csvFile) {
        this.csvPath = Paths.get(csvFile);
        load();
    }

    public synchronized void load() {
        reservations.clear();
        if (!Files.exists(csvPath)) return;
        try (BufferedReader br = Files.newBufferedReader(csvPath)) {
            String line;
            while ((line = br.readLine()) != null) {
                Reservation r = Reservation.fromCSV(line);
                if (r != null) reservations.add(r);
            }
        } catch (IOException e) {
            System.err.println("[ERROR] Failed to load reservations.csv");
            e.printStackTrace();
        }
    }

    public synchronized void save() {
        try (BufferedWriter bw = Files.newBufferedWriter(csvPath)) {
            for (Reservation r : reservations) {
                bw.write(r.toCSV());
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("[ERROR] Failed to save reservations.csv");
            e.printStackTrace();
        }
    }

    public synchronized List<Reservation> list() {
        return new ArrayList<>(reservations);
    }

    public synchronized Reservation add(String name, String phone, String date, String time, int people, int tableNo) {
        int id = 1;
        if (!reservations.isEmpty()) {
            id = reservations.get(reservations.size()-1).getId() + 1;
        }
        Reservation r = new Reservation(id, name, phone, date, time, people, tableNo);
        reservations.add(r);
        save();
        return r;
    }

    public synchronized boolean update(int id, String name, String phone, String date, String time, int people, int tableNo) {
        for (int i=0;i<reservations.size();i++) {
            if (reservations.get(i).getId() == id) {
                reservations.set(i, new Reservation(id, name, phone, date, time, people, tableNo));
                save();
                return true;
            }
        }
        return false;
    }

    public synchronized boolean delete(int id) {
        Iterator<Reservation> it = reservations.iterator();
        while (it.hasNext()) {
            if (it.next().getId() == id) {
                it.remove();
                save();
                return true;
            }
        }
        return false;
    }
}
