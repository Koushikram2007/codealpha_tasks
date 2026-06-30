import java.io.*;
import java.util.*;


class Room {
    private int rNo;// Room Number
    private String ctgry; // Room Category (Standard, Deluxe, Suite)
    private double ppn; // Price per Night
    private boolean isAvail; // Availability Status

    public Room(int rNo, String ctgry, double ppn, boolean isAvail) {
        this.rNo = rNo;
        this.ctgry = ctgry;
        this.ppn = ppn;
        this.isAvail = isAvail;
    }

    public int getRNo() { return rNo; }
    public String getCtgry() { return ctgry; }
    public double getPPN() { return ppn; }
    public boolean isAvail() { return isAvail; }
    public void setAvail(boolean avail) { this.isAvail = avail; }

    public String toCsvString() {
        return rNo + "," + ctgry + "," + ppn + "," + isAvail;
    }

    public static Room fromCsvString(String csv) {
        String[] parts = csv.split(",");
        int num = Integer.parseInt(parts[0]);
        String cat = parts[1];
        double price = Double.parseDouble(parts[2]);
        boolean avail = Boolean.parseBoolean(parts[3]);
        return new Room(num, cat, price, avail);
    }
}
class Booking {
    private String bId;// Booking ID
    private String gName;// Guest Name
    private int rNo;
    private int nights;
    private double tPaid;// Total Paid

    public Booking(String bId, String gName, int rNo, int nights, double tPaid) {
        this.bId = bId;
        this.gName = gName;
        this.rNo = rNo;
        this.nights = nights;
        this.tPaid = tPaid;
    }

    public String getBId() { return bId; }
    public String getGName() { return gName; }
    public int getRNo() { return rNo; }
    public int getNights() { return nights; }
    public double getTPaid() { return tPaid; }

    public String toCsvString() {
        return bId + "," + gName + "," + rNo + "," + nights + "," + tPaid;
    }

    public static Booking fromCsvString(String csv) {
        String[] parts = csv.split(",");
        return new Booking(parts[0], parts[1], Integer.parseInt(parts[2]), Integer.parseInt(parts[3]), Double.parseDouble(parts[4]));
    }
}

class HotelEngine {
    private final Map<Integer, Room> rooms = new HashMap<>();
    private final Map<String, Booking> bookings = new HashMap<>();
    private static final String R_FILE = "rooms_db.txt";// Room Database File
    private static final String B_FILE = "bookings_db.txt";// Booking Database File

    public HotelEngine() {
        loadData();
    }

    private void loadData() {
        File roomsFile = new File(R_FILE);
        if (!roomsFile.exists()) {
            rooms.put(101, new Room(101, "Standard", 100.0, true));
            rooms.put(102, new Room(102, "Standard", 100.0, true));
            rooms.put(201, new Room(201, "Deluxe", 180.0, true));
            rooms.put(202, new Room(202, "Deluxe", 180.0, true));
            rooms.put(301, new Room(301, "Suite", 350.0, true));
            saveData();
        } else {
            try (BufferedReader br = new BufferedReader(new FileReader(R_FILE))) {
                String line;
                while ((line = br.readLine()) != null) {
                    if (line.trim().isEmpty()) continue;
                    Room room = Room.fromCsvString(line);
                    rooms.put(room.getRNo(), room);
                }
            } catch (IOException e) {
                System.out.println("Error loading room data: " + e.getMessage());
            }
        }

        File bookingsFile = new File(B_FILE);
        if (bookingsFile.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(B_FILE))) {
                String line;
                while ((line = br.readLine()) != null) {
                    if (line.trim().isEmpty()) continue;
                    Booking booking = Booking.fromCsvString(line);
                    bookings.put(booking.getBId(), booking);
                }
            } catch (IOException e) {
                System.out.println("Error loading booking data: " + e.getMessage());
            }
        }
    }

    private void saveData() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(R_FILE))) {
            for (Room room : rooms.values()) {
                pw.println(room.toCsvString());
            }
        } catch (IOException e) {
            System.out.println("Error saving room data.");
        }

        try (PrintWriter pw = new PrintWriter(new FileWriter(B_FILE))) {
            for (Booking booking : bookings.values()) {
                pw.println(booking.toCsvString());
            }
        } catch (IOException e) {
            System.out.println("Error saving booking data.");
        }
    }

    public void searchRooms(String ctgry) {
        System.out.println("\n--- Available Rooms " + (ctgry.isEmpty() ? "" : "(" + ctgry + ")") + " ---");
        System.out.printf("%-10s%-15s%-12s\n", "Room No.", "Category", "Price/Night");
        System.out.println("-------------------------------------");
        boolean found = false;

        for (Room room : rooms.values()) {
            if (room.isAvail()) { 
                if (ctgry.isEmpty() || room.getCtgry().equalsIgnoreCase(ctgry)) {
                    System.out.printf("%-10d%-15s$%-12.2f\n", room.getRNo(), room.getCtgry(), room.getPPN());
                    found = true;
                }
            }
        }
        if (!found) {
            System.out.println("No matching available rooms found.");
        }
    }

    public void bookRoom(String gName, int rNo, int nights, Scanner sc) {
        Room room = rooms.get(rNo);
        if (room == null) {
            System.out.println("Invalid Room Number.");
            return;
        }
        if (!room.isAvail()) {
            System.out.println("Sorry, this room is already booked.");
            return;
        }

        double tCost = room.getPPN() * nights;
        System.out.printf("\nTotal Amount Due: $%.2f\n", tCost);
        System.out.print("Proceed to simulated payment? (y/n): ");
        String confirm = sc.nextLine().trim().toLowerCase();

        if (confirm.equals("y")) {
            System.out.println("Processing secure simulation transaction...");
            String bId = "BK" + (1000 + new Random().nextInt(9000));
            room.setAvail(false);
            Booking newBooking = new Booking(bId, gName, rNo, nights, tCost);
            bookings.put(bId, newBooking);
            saveData();
            System.out.println("Payment Successful! Booking Confirmed. Your Booking ID is: " + bId);
        } else {
            System.out.println("Booking cancelled.");
        }
    }

    public void cancelReservation(String bId) {
        Booking booking = bookings.get(bId);
        if (booking == null) {
            System.out.println("Booking ID not found.");
            return;
        }

        Room room = rooms.get(booking.getRNo());
        if (room != null) {
            room.setAvail(true);
        }
        bookings.remove(bId);
        saveData();
        
        System.out.println("Reservation " + bId + " has been cancelled. Room " + booking.getRNo() + " is now vacant.");
    }

    public void viewBooking(String bId) {
        Booking b = bookings.get(bId);
        if (b == null) {
            System.out.println("Booking ID not found.");
            return;
        }
        Room r = rooms.get(b.getRNo());

        System.out.println("\n======================================");
        System.out.println("       RESERVATION DETAILS: " + b.getBId());
        System.out.println("======================================");
        System.out.println(" Guest Name:     " + b.getGName());
        System.out.println(" Room Number:    " + b.getRNo() + " (" + (r != null ? r.getCtgry() : "N/A") + ")");
        System.out.println(" Stay Duration:  " + b.getNights() + " night(s)");
        System.out.printf(" Total Paid:     $%.2f\n", b.getTPaid());
        System.out.println(" Status:         Confirmed & Active");
        System.out.println("======================================");
    }
}

public class HotelReservationSystem {
    public static void main(String[] args) {
        HotelEngine hotel = new HotelEngine();
        Scanner scanner = new Scanner(System.in);
        
        while (true) {
            System.out.println("\n HOTEL RESERVATION MANAGEMENT SYSTEM");
            System.out.println("1. Search Available Rooms");
            System.out.println("2. Book a Room");
            System.out.println("3. Cancel a Reservation");
            System.out.println("4. View Booking Details");
            System.out.println("5. Exit");
            System.out.print("Select an option (1-5): ");
            
            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1":
                    System.out.print("Enter category filter (Leave blank for all - Standard/Deluxe/Suite): ");
                    String cat = scanner.nextLine().trim();
                    hotel.searchRooms(cat);
                    break;
                    
                case "2":
                    System.out.print("Enter Guest Name: ");
                    String name = scanner.nextLine().trim();
                    try {
                        System.out.print("Enter Room Number to Book: ");
                        int rmNo = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Enter Number of Nights: ");
                        int nights = Integer.parseInt(scanner.nextLine().trim());
                        if (nights <= 0) throw new NumberFormatException();
                        
                        hotel.bookRoom(name, rmNo, nights, scanner);
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid numeric inputs. Booking aborted.");
                    }
                    break;
                    
                case "3":
                    System.out.print("Enter Booking ID to cancel: ");
                    String cancelId = scanner.nextLine().trim().toUpperCase();
                    hotel.cancelReservation(cancelId);
                    break;
                    
                case "4":
                    System.out.print("Enter Booking ID: ");
                    String viewId = scanner.nextLine().trim().toUpperCase();
                    hotel.viewBooking(viewId);
                    break;
                    
                case "5":
                    System.out.println("Thank you for using the Hotel Reservation System! Goodbye.");
                    scanner.close();
                    System.exit(0);
                    
                default:
                    System.out.println(" Invalid choice. Please try again.");
            }
        }
    }
}