package app;

public class Reservation {
    private int id;
    private String name;
    private String phone;
    private String date; // yyyy-mm-dd
    private String time; // HH:MM
    private int people;
    private int tableNo;

    public Reservation(int id, String name, String phone, String date, String time, int people, int tableNo) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.date = date;
        this.time = time;
        this.people = people;
        this.tableNo = tableNo;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getDate() { return date; }
    public String getTime() { return time; }
    public int getPeople() { return people; }
    public int getTableNo() { return tableNo; }

    public String toCSV() {
        String n = name.replace(",", " ");
        String p = phone.replace(",", " ");
        return id + "," + n + "," + p + "," + date + "," + time + "," + people + "," + tableNo;
    }

    public static Reservation fromCSV(String line) {
        String[] parts = line.split(",");
        if (parts.length < 7) return null;
        try {
            int id = Integer.parseInt(parts[0]);
            String name = parts[1];
            String phone = parts[2];
            String date = parts[3];
            String time = parts[4];
            int people = Integer.parseInt(parts[5]);
            int tableNo = Integer.parseInt(parts[6]);
            return new Reservation(id, name, phone, date, time, people, tableNo);
        } catch (Exception e) {
            return null;
        }
    }
}
