import java.util.ArrayList;
import java.util.Scanner;

public class Application {

    private final HotelService hotelService;

    public Application() {
        Database database = new Database();
        UserService userService = new UserService(database);
        hotelService = new HotelService(userService, database);
    }

    public void run() {
        Scanner scanner = new Scanner(System.in);
        while (true) if (!commandProcessor(scanner)) break;
    }

    private boolean commandProcessor(Scanner scanner) {
        String[] inputs = scanner.nextLine().split("#");
        String mainCommand = inputs[0];
        if (inputs.length < 2)
            return false;
        String[] parts = inputs[1].split("\\|");
        switch (mainCommand) {
            case "add-category" -> System.out.println(hotelService.addCategory(
                    parts[0], parts[1], parts[2], parts[3], parts[4]));
            case "add-hotel" -> System.out.println(hotelService.addHotel(
                    parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], parts[6], parts[7]));
            case "add-resource" -> System.out.println(hotelService.addResource(
                    parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], parts[6], parts[7], parts[8]));
            case "edit-resource" -> System.out.println(hotelService.editResource(
                    parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], parts[6], parts[7], parts[8]));
            case "remove-resource" -> System.out.println(hotelService.removeResource(
                    parts[0], parts[1], parts[2], parts[3]));
            case "add-staff" -> System.out.println(hotelService.addStaff(
                    parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], parts[6], parts[7], parts[8], parts[9], parts[10]));
            case "edit-staff" -> System.out.println(hotelService.editStaff(
                    parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], parts[6], parts[7], parts[8], parts[9], parts[10]));
            case "remove-staff" -> System.out.println(hotelService.removeStaff(
                    parts[0], parts[1], parts[2]));
            case "add-service" -> System.out.println(hotelService.addService(
                    parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], parts[6], parts[7], parts[8]));
            case "edit-service" -> System.out.println(hotelService.editService(
                    parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], parts[6], parts[7], parts[8]));
            case "remove-service" -> System.out.println(hotelService.removeService(
                    parts[0], parts[1], parts[2], parts[3]));
            case "add-guest" -> System.out.println(hotelService.addGuest(
                    parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], parts[6], parts[7], parts[8]));
            case "edit-guest" -> System.out.println(hotelService.editGuest(
                    parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], parts[6], parts[7], parts[8]));
            case "remove-guest" -> System.out.println(hotelService.removeGuest(
                    parts[0], parts[1], parts[2]));
            case "reserve" -> System.out.println(hotelService.reserve(
                    parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], parts[6], parts[7]));
            case "cancel-reserve" -> System.out.println(hotelService.cancelReserve(
                    parts[0], parts[1], parts[2], parts[3], parts[4]));
            case "check-in" -> System.out.println(hotelService.checkin(
                    parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], parts[6]));
            case "check-out" -> System.out.println(hotelService.checkout(
                    parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], parts[6]));
            case "use-service" -> System.out.println(hotelService.useService(
                    parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], parts[6]));
            case "pay" -> System.out.println(hotelService.pay(
                    parts[0], parts[1], parts[2], parts[3], parts[4]));
            case "buy-timeshare" -> System.out.println(hotelService.buyTimeshare(
                    parts[0], parts[1], parts[2], parts[3], parts[4]));
            case "add-comment" -> System.out.println(hotelService.addComment(
                    parts[0], parts[1], parts[2], parts[3], parts[4]));
            case "hotel-report" -> System.out.println(hotelService.hotelReport(
                    parts[0], parts[1], parts[2]));
            case "category-report" -> System.out.println(hotelService.categoryReport(
                    parts[0], parts[1], parts[2], parts[3]));

            case "view-balance" -> {
                ArrayList<String> histories = hotelService.viewBalance(
                        parts[0], parts[1]);
                for (String hist : histories) System.out.println(hist);
            }
            case "search" -> {
                ArrayList<String> reports = hotelService.search(
                        parts[0]);
                for (int i = 0; i < reports.size(); i++) {
                    System.out.print(reports.get(i));
                    if (i != reports.size() - 1) System.out.print("|");
                    else System.out.print("\n");
                }
            }
            case "search-guest" -> {
                ArrayList<String> reports = hotelService.searchGuest(
                        parts[0], parts[1], parts[2]);
                for (int i = 0; i < reports.size(); i++) {
                    System.out.print(reports.get(i));
                    if (i != reports.size() - 1) System.out.print("|");
                    else System.out.print("\n");
                }
            }
            case "report-overdue-checkout" -> {
                ArrayList<String> reports = hotelService.reportOverdueCheckout(
                        parts[0], parts[1], parts[2], parts[3], parts[4]);
                for (int i = 0; i < reports.size(); i++) {
                    System.out.print(reports.get(i));
                    if (i != reports.size() - 1) System.out.print("|");
                    else System.out.print("\n");
                }
            }
            case "report-revenue" -> {
                ArrayList<String> histories = hotelService.reportRevenue(
                        parts[0], parts[1]);
                for (String hist : histories) System.out.println(hist);
            }

            default -> System.out.println("Command is invalid");
        }
        return true;
    }

}
