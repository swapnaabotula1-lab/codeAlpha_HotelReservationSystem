import java.io.*;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;

enum RoomType {
    STANDARD(1500, 2),
    DELUXE(2500, 3),
    SUITE(4000, 4);

    final double price;
    final int capacity;

    RoomType(double price, int capacity) {
        this.price = price;
        this.capacity = capacity;
    }
}

class Room {
    int roomNumber;
    RoomType type;

    Room(int roomNumber, RoomType type) {
        this.roomNumber = roomNumber;
        this.type = type;
    }
}

class Booking {
    String bookingId;
    String customerName;
    String phone;
    int roomNumber;
    RoomType roomType;
    int guests;
    LocalDate checkIn;
    LocalDate checkOut;
    double amount;
    String status;

    Booking(String bookingId, String customerName, String phone,
            int roomNumber, RoomType roomType, int guests,
            LocalDate checkIn, LocalDate checkOut,
            double amount, String status) {

        this.bookingId = bookingId;
        this.customerName = customerName;
        this.phone = phone;
        this.roomNumber = roomNumber;
        this.roomType = roomType;
        this.guests = guests;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.amount = amount;
        this.status = status;
    }
}

public class HotelReservationSystem {

    static Scanner sc = new Scanner(System.in);

    static ArrayList<Room> rooms = new ArrayList<>();
    static ArrayList<Booking> bookings = new ArrayList<>();

    static final String FILE_NAME = "bookings.txt";
    static void initializeRooms() {

        for (int i = 101; i <= 104; i++) {
            rooms.add(new Room(i, RoomType.STANDARD));
        }

        for (int i = 201; i <= 203; i++) {
            rooms.add(new Room(i, RoomType.DELUXE));
        }

        for (int i = 301; i <= 302; i++) {
            rooms.add(new Room(i, RoomType.SUITE));
        }
    }
    static String readText(String message) {
        while (true) {
            System.out.print(message);
            String value = sc.nextLine().trim();

            if (!value.isEmpty() && !value.contains("|")) {
                return value;
            }

            System.out.println("Invalid input. Please try again.");
        }
    }

    static int readInt(String message, int min, int max) {
        while (true) {
            System.out.print(message);
            try {
                int value = Integer.parseInt(sc.nextLine().trim());

                if (value >= min && value <= max) {
                    return value;
                }
            } catch (NumberFormatException e) {
            }
            System.out.println("Enter a valid number between "
                    + min + " and " + max + ".");
        }
    }
    static String readPhone() {
        while (true) {
            String phone = readText("Enter phone number: ");

            if (phone.matches("[0-9]{7,15}")) {
                return phone;
            }

            System.out.println("Phone number must contain 7-15 digits.");
        }
    }
    static LocalDate readDate(String message, LocalDate minimum) {
        while (true) {
            try {
                System.out.print(message);
                LocalDate date = LocalDate.parse(sc.nextLine().trim());

                if (!date.isBefore(minimum)) {
                    return date;
                }

                System.out.println("Invalid date. Please enter a date "
                        + "on or after " + minimum);

            } catch (Exception e) {
                System.out.println("Enter date in YYYY-MM-DD format.");
            }
        }
    }
    static boolean isAvailable(Room room,
                               LocalDate checkIn,
                               LocalDate checkOut) {
        for (Booking b : bookings) {
            if (b.roomNumber == room.roomNumber
                    && b.status.equals("CONFIRMED")) {
                boolean overlap =
                        checkIn.isBefore(b.checkOut)
                        && b.checkIn.isBefore(checkOut);
                if (overlap) {
                    return false;
                }
            }
        }
        return true;
    }
    static ArrayList<Room> searchRooms(
            RoomType type,
            LocalDate checkIn,
            LocalDate checkOut,
            int guests) {
        ArrayList<Room> available = new ArrayList<>();
        System.out.println("\n------ AVAILABLE ROOMS ------");
        for (Room room : rooms) {
            if (room.type == type
                    && room.type.capacity >= guests
                    && isAvailable(room, checkIn, checkOut)) {
                available.add(room);
                System.out.println("Room Number: " + room.roomNumber);
                System.out.println("Category: " + room.type);
                System.out.println("Price per night: Rs."
                        + room.type.price);
                System.out.println("---------------------------");
            }
        }
        if (available.isEmpty()) {
            System.out.println("No rooms available for these dates.");
        }
        return available;
    }
    static String generateBookingId() {
        int max = 0;
        for (Booking b : bookings) {
            try {
                int number = Integer.parseInt(
                        b.bookingId.substring(2));
                max = Math.max(max, number);
            } catch (Exception e) {
            }
        }
        return String.format("HR%06d", max + 1);
    }
    static boolean makePayment(double amount) {
        System.out.println("\n------ PAYMENT ------");
        System.out.printf("Total Amount: Rs.%.2f%n", amount);
        System.out.println("1. Pay Now");
        System.out.println("2. Cancel Payment");
        int choice = readInt("Choose payment option: ", 1, 2);
        if (choice == 1) {
            System.out.println("Payment successful!");
            return true;
        }
        System.out.println("Payment cancelled.");
        return false;
    }
    static void bookRoom() {
        System.out.println("\n------ ROOM BOOKING ------");
        String name = readText("Customer Name: ");
        String phone = readPhone();
        LocalDate checkIn = readDate(
                "Check-in Date (YYYY-MM-DD): ",
                LocalDate.now());
        LocalDate checkOut = readDate(
                "Check-out Date (YYYY-MM-DD): ",
                checkIn.plusDays(1));
        int guests = readInt("Number of Guests: ", 1, 4);
        System.out.println("\nRoom Categories:");
        for (RoomType type : RoomType.values()) {
            System.out.println(type.ordinal() + 1 + ". "+ type + " - Rs." + type.price+ " per night (Maximum "
                    + type.capacity + " guests)");
        }
        int typeChoice = readInt("Select room category: ",
                1, RoomType.values().length);
        RoomType selectedType =
                RoomType.values()[typeChoice - 1];
        if (guests > selectedType.capacity) {
            System.out.println("Guest count exceeds room capacity.");
            return;
        }
        ArrayList<Room> available = searchRooms(
                selectedType, checkIn, checkOut, guests);
        if (available.isEmpty()) {
            return;
        }
        int roomNumber = readInt(
                "Enter room number to book: ", 1, 999);
        Room selectedRoom = null;
        for (Room room : available) {
            if (room.roomNumber == roomNumber) {
                selectedRoom = room;
                break;
            }
        }
        if (selectedRoom == null) {
            System.out.println("Invalid room selection.");
            return;
        }
        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        double amount = nights * selectedType.price;
        System.out.println("\n------ BOOKING SUMMARY ------");
        System.out.println("Customer: " + name);
        System.out.println("Phone: " + phone);
        System.out.println("Room: " + roomNumber);
        System.out.println("Category: " + selectedType);
        System.out.println("Guests: " + guests);
        System.out.println("Check-in: " + checkIn);
        System.out.println("Check-out: " + checkOut);
        System.out.println("Nights: " + nights);
        System.out.printf("Total: Rs.%.2f%n", amount);
        if (!makePayment(amount)) {
            return;
        }
        String bookingId = generateBookingId();

        Booking booking = new Booking(
                bookingId, name, phone,
                roomNumber, selectedType, guests,
                checkIn, checkOut, amount,
                "CONFIRMED");

        bookings.add(booking);
        saveBookings();
        System.out.println("\nBooking successful!");
        System.out.println("Your Booking ID: " + bookingId);
    }
    static void displayBooking(Booking b) {

        System.out.println("\n------ BOOKING DETAILS ------");
        System.out.println("Booking ID: " + b.bookingId);
        System.out.println("Customer: " + b.customerName);
        System.out.println("Phone: " + b.phone);
        System.out.println("Room Number: " + b.roomNumber);
        System.out.println("Room Type: " + b.roomType);
        System.out.println("Guests: " + b.guests);
        System.out.println("Check-in: " + b.checkIn);
        System.out.println("Check-out: " + b.checkOut);
        System.out.printf("Amount: Rs.%.2f%n", b.amount);
        System.out.println("Status: " + b.status);
    }
    static void viewBooking() {

        String id = readText("Enter Booking ID: ");

        for (Booking b : bookings) {

            if (b.bookingId.equalsIgnoreCase(id)) {
                displayBooking(b);
                return;
            }
        }

        System.out.println("Booking not found.");
    }
    static void viewAllBookings() {

        System.out.println("\n------ ALL BOOKINGS ------");

        if (bookings.isEmpty()) {
            System.out.println("No bookings found.");
            return;
        }

        for (Booking b : bookings) {
            displayBooking(b);
        }
    }
    static void cancelBooking() {

        String id = readText("Enter Booking ID to cancel: ");

        for (Booking b : bookings) {

            if (b.bookingId.equalsIgnoreCase(id)) {

                if (!b.status.equals("CONFIRMED")) {
                    System.out.println("Booking is already cancelled.");
                    return;
                }

                b.status = "CANCELLED";
                saveBookings();

                System.out.println("Booking cancelled successfully.");
                System.out.println(
                        "Payment refund is not processed in this simulation.");
                return;
            }
        }
        System.out.println("Booking ID not found.");
    }
    static void saveBookings() {

        try (PrintWriter writer =
                     new PrintWriter(new FileWriter(FILE_NAME))) {

            for (Booking b : bookings) {

                writer.println(
                        b.bookingId + "|" +
                        b.customerName + "|" +
                        b.phone + "|" +
                        b.roomNumber + "|" +
                        b.roomType + "|" +
                        b.guests + "|" +
                        b.checkIn + "|" +
                        b.checkOut + "|" +
                        b.amount + "|" +
                        b.status);
            }
        } catch (IOException e) {
            System.out.println("Error saving bookings: "
                    + e.getMessage());
        }
    }
    static void loadBookings() {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return;
        }
        try (BufferedReader reader =
                     new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                try {
                    String[] data = line.split("\\|", -1);

                    if (data.length != 10) {
                        continue;
                    }
                    Booking b = new Booking(
                            data[0],
                            data[1],
                            data[2],
                            Integer.parseInt(data[3]),
                            RoomType.valueOf(data[4]),
                            Integer.parseInt(data[5]),
                            LocalDate.parse(data[6]),
                            LocalDate.parse(data[7]),
                            Double.parseDouble(data[8]),
                            data[9]);
                    bookings.add(b);
                } catch (Exception e) {
                    System.out.println("Skipping invalid booking record.");
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading bookings: "+ e.getMessage());
        }
    }
    public static void main(String[] args) {
        initializeRooms();
        loadBookings();
        System.out.println("================================");
        System.out.println("   HOTEL RESERVATION SYSTEM");
        System.out.println("================================");
        while (true) {
            System.out.println("\n1. Search Available Rooms");
            System.out.println("2. Book a Room");
            System.out.println("3. View Booking Details");
            System.out.println("4. Cancel Reservation");
            System.out.println("5. View All Bookings");
            System.out.println("6. Exit");
            int choice = readInt("Enter your choice: ", 1, 6);
            switch (choice) {
                case 1: {
                    LocalDate in = readDate(
                            "Check-in (YYYY-MM-DD): ",
                            LocalDate.now());
                    LocalDate out = readDate(
                            "Check-out (YYYY-MM-DD): ",
                            in.plusDays(1));
                    System.out.println("\nRoom Categories:");
                    for (RoomType type : RoomType.values()) {
                        System.out.println((type.ordinal() + 1)
                                + ". " + type);
                    }
                    int typeChoice = readInt(
                            "Select category: ", 1, 3);
                    int guests = readInt(
                            "Number of guests: ", 1, 4);
                    searchRooms(
                            RoomType.values()[typeChoice - 1],
                            in, out, guests);
                    break;
                }
                case 2:
                    bookRoom();
                    break;
                case 3:
                    viewBooking();
                    break;
                case 4:
                    cancelBooking();
                    break;
                case 5:
                    viewAllBookings();
                    break;
                case 6:
                    saveBookings();
                    System.out.println(
                            "Thank you for using our hotel system!");
                    sc.close();
                    return;
            }
        }
    }
}