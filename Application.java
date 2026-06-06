import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

public class Application {

    private boolean keepRunning;
    private Admin admin;
    private Manager manager;

    private final HashMap<String, Guest> guests;
    private final HashMap<String, Staff> staffs;
    private final HashMap<String, Hotel> hotels;
    private final HashMap<String, RoomCategory> roomCategory;

    public Application() {
        hotels = new HashMap<String, Hotel>();
        roomCategory = new HashMap<String, RoomCategory>();
        guests = new HashMap<String, Guest>();
        staffs = new HashMap<String, Staff>();

        admin = new Admin(staffs);
        manager = new Manager();
        keepRunning = true;
        Scanner scanner = new Scanner(System.in);

        while (keepRunning) {
            if (!commandProcessor(scanner)) break;
        }
    }

    private boolean commandProcessor(Scanner scanner) {

        String[] inputs = scanner.nextLine().split("#");
        String mainCommand = inputs[0];
        if (inputs.length < 2)
            return false;
        String[] parts = inputs[1].split("\\|");

        switch (mainCommand) {
            case "add-hotel" -> {
                if (!isAdminExist(parts[0], parts[1])) break;
                System.out.println(admin.addHotel(parts, hotels));
            }
            case "add-room-category" -> {
                if (!isAdminExist(parts[0], parts[1])) break;
                System.out.println(admin.addRoomCategory(parts, roomCategory));
            }
            case "add-room" -> {
                Hotel hotel = hotels.get(parts[7]);
                if (!isHotelExist(hotel) ||
                        !isManagerExist(parts[0], parts[1], hotel) ||
                        !isRoomCategoryExist(parts[6])) break;
                System.out.println(manager.addRoom(parts, hotel));
            }
            case "edit-room" -> {
                Hotel hotel = hotels.get(parts[3]);
                if (!isHotelExist(hotel) ||
                        !isManagerExist(parts[0], parts[1], hotel)) break;
                if (!parts[7].equals("-") && !isRoomCategoryExist(parts[7])) break;
                System.out.println(manager.editRoom(parts, hotel));
            }
            case "remove-room" -> {
                Hotel hotel = hotels.get(parts[3]);
                if (!isHotelExist(hotel) ||
                        !isManagerExist(parts[0], parts[1], hotel)) break;
                System.out.println(manager.removeRoom(parts, hotel));
            }
            case "add-service" -> {
                Hotel hotel = hotels.get(parts[8]);
                if (!isHotelExist(hotel) || !isManagerExist(parts[0], parts[1], hotel)) break;
                System.out.println(manager.addService(parts, hotel));
            }
            case "edit-service" -> {
                Hotel hotel = hotels.get(parts[3]);
                if (!isHotelExist(hotel) || !isManagerExist(parts[0], parts[1], hotel)) break;
                System.out.println(manager.editService(parts, hotel));
            }
            case "remove-service" -> {
                Hotel hotel = hotels.get(parts[3]);
                if (!isHotelExist(hotel) || !isManagerExist(parts[0], parts[1], hotel)) break;
                System.out.println(manager.removeService(parts, hotel));
            }
            case "add-guest" -> {
                if (!isAdminExist(parts[0], parts[1])) break;
                System.out.println(admin.addGuest(parts, guests));
            }
            case "edit-guest" -> {
                if (!isAdminExist(parts[0], parts[1])) break;
                System.out.println(admin.editGuest(parts, guests));
            }
            case "remove-guest" -> {
                if (!isAdminExist(parts[0], parts[1])) break;
                System.out.println(admin.removeGuest(parts, guests));
            }
            case "add-staff" -> {
                if (!isAdminExist(parts[0], parts[1]) || !isHotelExist(parts[10])) break;
                System.out.println(admin.addStaff(parts, staffs, guests));
            }
            case "edit-staff" -> {
                if (!isAdminExist(parts[0], parts[1])) break;
                System.out.println(admin.editStaff(parts, staffs));
            }
            case "remove-staff" -> {
                if (!isAdminExist(parts[0], parts[1])) break;
                System.out.println(admin.removeStaff(parts, staffs));
            }
            case "reserve" -> {
                Guest guest;
                if ((guest = isGuestValid(parts[0], parts[1])) == null) break;
                Hotel hotel = hotels.get(parts[2]);
                System.out.println(guest.reserve(parts, hotel));
            }
            case "cancel-reserve" -> {
                Guest guest;
                if ((guest = isGuestValid(parts[0], parts[1])) == null) break;
                System.out.println(guest.cancelReserve(parts));
            }
            case "check-in" -> {
                Hotel hotel = hotels.get(parts[2]);
                if (!isHotelExist(hotel)) break;
                Staff staff = isStaffExist(parts[0], parts[1], hotel);
                if (staff == null) break;
                System.out.println(staff.checkIn(parts, hotel));
            }
            case "check-out" -> {
                Hotel hotel = hotels.get(parts[2]);
                if (!isHotelExist(hotel)) break;
                Staff staff = isStaffExist(parts[0], parts[1], hotel);
                if (staff == null) break;
                System.out.println(staff.checkout(parts, hotel));
            }
            case "use-service" -> {
                Guest guest = isGuestValid(parts[0], parts[1]);
                Hotel hotel = hotels.get(parts[2]);
                if (guest == null || !isHotelExist(hotel)) break;
                System.out.println(guest.useService(parts, hotel));
            }
            case "pay" -> {
                Guest guest;
                if ((guest = isGuestValid(parts[0], parts[1])) == null) break;
                System.out.println(guest.pay(parts));
            }
            case "view-balance" -> {
                Guest guest;
                if ((guest = isGuestValid(parts[0], parts[1])) == null) break;
                System.out.println(guest.viewBalance());
            }
            case "search" -> {
                ArrayList<String> founded = search(parts[0]);
                if (founded.size() == 0) {
                    System.out.println("not-found");
                    break;
                }
                founded.sort(String.CASE_INSENSITIVE_ORDER);
                for (int i = 0; i < founded.size(); i++) {
                    System.out.print(founded.get(i) + (i != founded.size() - 1 ? "|" : "\n"));
                }
            }
            case "search-guest" -> {
                Staff staff = staffs.get(parts[0]);
                if (staff == null) {
                    System.out.println("not-found");
                    break;
                }
                if (!staff.verifyPass(parts[1])) {
                    System.out.println("invalid-pass");
                    break;
                }
                ArrayList<String> founded = staff.searchGuest(parts[2], guests);
                if (founded.size() == 0) {
                    System.out.println("not-found");
                    break;
                }
                Collections.reverse(founded);
                for (int i = 0; i < founded.size(); i++)
                    System.out.print(founded.get(i) + (i != founded.size() - 1 ? "|" : "\n"));
            }
            case "category-report" -> {
                Hotel hotel = hotels.get(parts[3]);
                if (!isHotelExist(hotel) || !isManagerExist(parts[0], parts[1], hotel)) break;
                if (!parts[2].equals("null") &&  roomCategory.get(parts[2]) == null) {
                    System.out.println("not-found");
                    break;
                }
                System.out.println(manager.categoryReport(parts[2], hotel));
            }
            case "hotel-report" -> {
                Hotel hotel = hotels.get(parts[2]);
                if (!isHotelExist(hotel) || !isManagerExist(parts[0], parts[1], hotel)) break;
                System.out.println(manager.hotelReport(hotel));
            }
            case "report-overdue-checkout" -> {
                Hotel hotel = hotels.get(parts[2]);
                if (!isHotelExist(hotel) || !isManagerExist(parts[0], parts[1], hotel)) break;

                LocalDateTime overDateTime = LocalDateTime.of(LocalDate.parse(parts[3]), LocalTime.parse(parts[4]));
                ArrayList<Integer> founded = manager.reportOverdueCheckout(hotel, overDateTime);
                if (founded.size() == 0) {
                    System.out.println("none");
                    break;
                }
                Collections.sort(founded);
                for (int i = 0; i < founded.size(); i++) {
                    System.out.print(founded.get(i) + (i != founded.size() - 1 ? "|" : "\n"));
                }
            }
            case "report-revenue" -> {
                if (!isAdminExist(parts[0], parts[1])) break;
                System.out.println("TOTAL " + admin.reportRevenue(hotels));
                for (Hotel hotel : hotels.values())
                    System.out.println(hotel.getId() + " " + hotel.getValue());
            }
            default -> System.out.println("Command is invalid");
        }
        return true;
    }

    private boolean isAdminExist(String staffId, String pass) {
        String log = admin.isAdmin(staffId, pass, staffs, guests);
        if (!log.equals("true")) {
            System.out.println(log);
            return false;
        }
        return true;
    }

    private boolean isHotelExist(Hotel hotel) {
        if (hotel == null || !hotels.containsKey(hotel.getId())) {
            System.out.println("not-found");
            return false;
        }
        return true;
    }

    private boolean isHotelExist(String hotelId) {
        if (hotels.get(hotelId) != null)
            return true;
        System.out.println("not-found");
        return false;
    }

    private boolean isManagerExist(String staffId, String pass, Hotel hotel) {
        String log = manager.isManager(staffId, pass, staffs, hotel);
        if (!log.equals("true")) {
            System.out.println(log);
            return false;
        }
        return true;
    }

    private Staff isStaffExist(String staffId, String pass, Hotel hotel) {
        Staff staff = staffs.get(staffId);
        if (staff == null) {
            System.out.println("not-found");
            return null;
        }
        if (!staff.verifyPass(pass)) {
            System.out.println("invalid-pass");
            return null;
        }
        if (!staff.getHotelId().equals(hotel.getId())) {
            System.out.println("permission-denied");
            return null;
        }
        return staff;
    }

    private boolean isRoomCategoryExist(String roomId) {
        if (roomId.equals("null") || roomCategory.get(roomId) != null)
            return true;
        System.out.println("not-found");
        return false;
    }

    private Guest isGuestValid(String guestId, String pass) {
        Guest guest = guests.get(guestId);
        if (guest == null) {
            System.out.println("not-found");
            return null;
        }
        if (!guest.verifyPass(pass)) {
            System.out.println("invalid-pass");
            return null;
        }
        return guest;
    }

    private ArrayList<String> search(String word) {
        ArrayList<String> hotelRoomId = new ArrayList<>();
        word = word.toLowerCase();
        try {
            Integer.parseInt(word);
            for (Hotel hotel : hotels.values()) {
                for (Room room : hotel.getRooms().values()) {
                    if (room.getIntId().contains(word))
                        hotelRoomId.add(hotel.getId() + "-" + room.getId());
                }
            }
        } catch (NumberFormatException e) {
            for (Hotel hotel : hotels.values()) {
                if (hotel.getName().toLowerCase().contains(word)) {
                    for (String roomId : hotel.getRooms().keySet())
                        hotelRoomId.add(hotel.getId() + "-" + roomId);
                }
            }
        }

        return hotelRoomId;
    }
}
