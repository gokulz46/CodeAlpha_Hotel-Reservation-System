import java.io.*;
import java.util.*;

// -------- ENUM --------
enum RoomType {
    STANDARD, DELUXE, SUITE
}

// -------- ROOM --------
class Room implements Serializable {
    int roomId;
    RoomType type;
    double pricePerNight;
    boolean available;

    Room(int roomId, RoomType type, double pricePerNight) {
        this.roomId = roomId;
        this.type = type;
        this.pricePerNight = pricePerNight;
        this.available = true;
    }
}

// -------- RESERVATION --------
class Reservation implements Serializable {
    int reservationId;
    int roomId;
    String customerName;
    int nights;
    double totalAmount;

    Reservation(int reservationId, int roomId, String customerName, int nights, double totalAmount) {
        this.reservationId = reservationId;
        this.roomId = roomId;
        this.customerName = customerName;
        this.nights = nights;
        this.totalAmount = totalAmount;
    }
}

// -------- PAYMENT (SIMULATION) --------
class PaymentService {
    static boolean processPayment(double amount) {
        System.out.println("Processing payment of Rs." + amount + " ...");
        return true; // simulated success
    }
}

// -------- FILE UTILS --------
class FileUtil {
    static <T> void save(String file, T data) throws IOException {
        ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file));
        oos.writeObject(data);
        oos.close();
    }

    static <T> T load(String file) throws IOException, ClassNotFoundException {
        File f = new File(file);
        if (!f.exists()) return null;
        ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file));
        T data = (T) ois.readObject();
        ois.close();
        return data;
    }
}

// -------- HOTEL SYSTEM --------
public class HotelReservationSystem {
    static final String ROOM_FILE = "rooms.dat";
    static final String RES_FILE = "reservations.dat";

    static List<Room> rooms = new ArrayList<>();
    static List<Reservation> reservations = new ArrayList<>();
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        loadData();
        seedRooms();

        while (true) {
            System.out.println("\n1. View Available Rooms\n2. Book Room\n3. Cancel Reservation\n4. View Reservations\n5. Exit");
            int choice = sc.nextInt();

            switch (choice) {
                case 1 -> viewRooms();
                case 2 -> bookRoom();
                case 3 -> cancelReservation();
                case 4 -> viewReservations();
                case 5 -> { saveData(); return; }
            }
        }
    }

    static void seedRooms() {
        if (!rooms.isEmpty()) return;
        rooms.add(new Room(101, RoomType.STANDARD, 1500));
        rooms.add(new Room(102, RoomType.DELUXE, 2500));
        rooms.add(new Room(103, RoomType.SUITE, 4000));
    }

    static void viewRooms() {
        for (Room r : rooms) {
            if (r.available)
                System.out.println(r.roomId + " | " + r.type + " | Rs." + r.pricePerNight);
        }
    }

    static void bookRoom() {
        System.out.print("Enter Room ID: ");
        int roomId = sc.nextInt();
        sc.nextLine();
        Room room = rooms.stream().filter(r -> r.roomId == roomId && r.available).findFirst().orElse(null);
        if (room == null) {
            System.out.println("Room not available");
            return;
        }

        System.out.print("Customer Name: ");
        String name = sc.nextLine();
        System.out.print("Number of nights: ");
        int nights = sc.nextInt();

        double total = nights * room.pricePerNight;
        if (PaymentService.processPayment(total)) {
            int resId = reservations.size() + 1;
            reservations.add(new Reservation(resId, roomId, name, nights, total));
            room.available = false;
            System.out.println("Booking confirmed. Reservation ID: " + resId);
        }
    }

    static void cancelReservation() {
        System.out.print("Enter Reservation ID: ");
        int id = sc.nextInt();
        Reservation res = reservations.stream().filter(r -> r.reservationId == id).findFirst().orElse(null);
        if (res == null) {
            System.out.println("Invalid Reservation ID");
            return;
        }
        rooms.stream().filter(r -> r.roomId == res.roomId).forEach(r -> r.available = true);
        reservations.remove(res);
        System.out.println("Reservation cancelled");
    }

    static void viewReservations() {
        for (Reservation r : reservations) {
            System.out.println("ID: " + r.reservationId + " | Room: " + r.roomId + " | " + r.customerName + " | Rs." + r.totalAmount);
        }
    }

    static void saveData() {
        try {
            FileUtil.save(ROOM_FILE, rooms);
            FileUtil.save(RES_FILE, reservations);
        } catch (Exception e) { e.printStackTrace(); }
    }

    static void loadData() {
        try {
            List<Room> r = FileUtil.load(ROOM_FILE);
            List<Reservation> res = FileUtil.load(RES_FILE);
            if (r != null) rooms = r;
            if (res != null) reservations = res;
        } catch (Exception ignored) {}
    }
}
