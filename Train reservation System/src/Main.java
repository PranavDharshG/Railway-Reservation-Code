import java.util.ArrayList;
import java.util.Objects;
import java.util.Scanner;
import java.util.Random;
import java.util.HashMap;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ArrayList<Coach> coaches = new ArrayList<>();
        HashMap<Long, Ticket> allTickets = new HashMap<>();
        DBHelper.loadData(coaches, allTickets);

        String ch = "y";
        while (Objects.equals(ch, "y")) {
            System.out.print("User / Admin: ");
            String type = scanner.nextLine();
            if (Objects.equals(type, "User")) {
                System.out.println("Welcome to Zoho Railways");
                System.out.println("1. Book a Ticket");
                System.out.println("2. Print the details");
                System.out.println("3. Cancel a Ticket");
                System.out.println("4. Exit");
                System.out.println();
                System.out.print("Enter your Choice: ");
                int choice = scanner.nextInt();
                scanner.nextLine();
                if (choice == 1) {
                    Book(scanner, coaches, allTickets);
                }
                else if (choice == 2) {
                    print(scanner, allTickets);
                }
                else if (choice == 3) {
                    cancelTicket(scanner, coaches, allTickets);
                }
                else if (choice == 4) {
                    System.out.println("Thank you for using Zoho Railways!!!");
                    break;
                }
                else {
                    System.out.println("Invalid Choice!!!");
                }
            }
            else if (Objects.equals(type, "Admin")) {
                System.out.println("1. Add a Cabin");
                System.out.println("2. Add a Coach");
                System.out.println("3. Exit");
                System.out.println();
                System.out.print("Enter your Choice: ");
                int choice = scanner.nextInt();
                scanner.nextLine();
                if (choice == 1) {
                    System.out.print("Enter Coach Number: ");
                    int coachNo = scanner.nextInt();
                    scanner.nextLine();
                    if (coachNo >= 1 && coachNo <= coaches.size()) {
                        add_cabin(scanner, coaches.get(coachNo - 1));
                        DBHelper.syncAll(coaches, allTickets);
                    }
                    else {
                        System.out.println("Invalid Coach Number!");
                    }
                }
                else if (choice == 2) {
                    add_coach(scanner, coaches);
                    DBHelper.syncAll(coaches, allTickets);
                }
                else if (choice == 3) {
                    System.out.println("Thank you for accessing Zoho Railways!");
                    break;
                }
                else {
                    System.out.println("Invalid Choice!");
                }
            }
            else {
                System.out.println("Invalid user type!!!");
            }
            System.out.print("Do you want to continue?(y/n): ");
            ch = scanner.nextLine();
        }
        scanner.close();
    }
    public static void Book(Scanner scanner, ArrayList<Coach> coaches, HashMap<Long, Ticket> allTickets) {
        System.out.print("Enter the number of passengers: ");
        int n = scanner.nextInt();
        scanner.nextLine();
        if (n <= 0) {
            System.out.println("Invalid number of passengers!!");
            return;
        }
        Random random = new Random();
        long pnr = 100000 + random.nextInt(900000);
        while (allTickets.containsKey(pnr)) {
            pnr = 100000 + random.nextInt(900000);
        }
        Ticket ticket = new Ticket(pnr);
        int sNo = 1;
        boolean hasInfant = false;
        for (int i = 1; i <= n; i++) {
            System.out.print("Enter the name of the passenger: ");
            String name = scanner.nextLine();
            System.out.print("Enter the age of the passenger: ");
            int age = scanner.nextInt();
            scanner.nextLine();
            if (age < 5) {
                hasInfant = true;
                System.out.println("No ticket for Children below 5 years old!!");
                continue;
            }
            System.out.print("Enter the birth preference(LB/MB/UB/SU or NA): ");
            String preference = scanner.nextLine();
            Passenger passenger = new Passenger(sNo, name, age, preference);
            ticket.addPassenger(passenger);
            sNo++;
        }
        if (ticket.passengers.isEmpty()) {
            System.out.println("No valid passengers!!");
            return;
        }
        if (hasInfant) {
            Passenger p = ticket.passengers.get(0);
            for (int c = 0; c < coaches.size(); c++) {
                Coach coach = coaches.get(c);
                for (Berth b : coach.berths.values()) {
                    if (b.berthType.equals("LB") && b.status.equals("AVL")) {
                        b.status = "CNF";
                        b.passenger = p;
                        p.berthNo = b.berthNo;
                        p.berthType = b.berthType;
                        p.bookingStatus = "CNF";
                        p.currentStatus = "CNF";
                        p.coachNo = c + 1;
                        System.out.println("Lower berth allotted for infant group!");
                        break;
                    }
                }
                if (p.bookingStatus.equals("CNF")) {
                    break;
                }
            }
        }
        for (Passenger p : ticket.passengers) {
            if (!p.bookingStatus.equals("--")) {
                continue;
            }
            for (int c = 0; c < coaches.size(); c++) {
                Coach coach = coaches.get(c);
                Berth b = null;
                if (!p.preference.equalsIgnoreCase("NA")) {
                    for (Berth berth : coach.berths.values()) {
                        if (berth.berthType.equalsIgnoreCase(p.preference) && berth.status.equals("AVL")) {
                            b = berth;
                            break;
                        }
                    }
                }
                else if (p.age > 60) {
                    for (Berth berth : coach.berths.values()) {
                        if (berth.berthType.equals("LB") && berth.status.equals("AVL")) {
                            b = berth;
                            break;
                        }
                    }
                }
                if (b == null) {
                    String[] types = {"LB", "MB", "UB", "SU"};
                    for (String type : types) {
                        for (Berth berth : coach.berths.values()) {
                            if (berth.berthType.equals(type) && berth.status.equals("AVL")) {
                                b = berth;
                                break;
                            }
                        }
                        if (b != null) {
                            break;
                        }
                    }
                }
                if (b != null) {
                    b.status = "CNF";
                    b.passenger = p;
                    p.berthNo = b.berthNo;
                    p.berthType = b.berthType;
                    p.bookingStatus = "CNF";
                    p.currentStatus = "CNF";
                    p.coachNo = c + 1;
                    System.out.println(p.name + " allotted berth: " + b.berthNo + "/" + b.berthType + " in Coach " + (c + 1));
                    break;
                }
            }
        }
        for (Passenger p : ticket.passengers) {
            if (!p.bookingStatus.equals("--")) {
                continue;
            }
            for (int c = 0; c < coaches.size(); c++) {
                Coach coach = coaches.get(c);
                int cabins = (coach.berths.size() - 16) / 8;
                int racCapacity = 4 + (cabins * 2);
                if (coach.racPassengers.size() < racCapacity) {
                    coach.racPassengers.add(p);
                    p.bookingStatus = "RAC";
                    p.currentStatus = "RAC" + coach.racPassengers.size();
                    p.coachNo = c + 1;
                    System.out.println(p.name + " allotted " + p.currentStatus + " in Coach " + (c + 1));
                    break;
                }
            }
        }
        for (Passenger p : ticket.passengers) {
            if (!p.bookingStatus.equals("--")) {
                continue;
            }
            for (int c = 0; c < coaches.size(); c++) {
                Coach coach = coaches.get(c);
                int cabins = (coach.berths.size() - 16) / 8;
                int wlCapacity = 2 + (cabins * 2);
                if (coach.waitingList.size() < wlCapacity) {
                    coach.waitingList.add(p);
                    p.bookingStatus = "WL";
                    p.currentStatus = "WL" + coach.waitingList.size();
                    p.coachNo = c + 1;
                    System.out.println(p.name + " allotted " + p.currentStatus + " in Coach " + (c + 1));
                    break;
                }
            }
        }
        for (Passenger p : ticket.passengers) {
            if (p.bookingStatus.equals("--")) {
                System.out.println("No tickets available for " + p.name);
            }
        }
        allTickets.put(pnr, ticket);
        DBHelper.saveBooking(ticket, coaches);
        System.out.println("PNR: " + pnr);
        System.out.println("Number of ticketed passengers: " + ticket.passengers.size());
    }
    public static void print(Scanner scanner, HashMap<Long, Ticket> allTickets) {
        System.out.print("Enter the PNR number: ");
        long pnr = scanner.nextLong();
        scanner.nextLine();
        if (!allTickets.containsKey(pnr)) {
            System.out.println("Invalid PNR! No ticket found.");
            return;
        }
        Ticket ticket = allTickets.get(pnr);
        System.out.println("\nPNR: " + ticket.pnr);
        System.out.println("---------------------------------------------------------------");
        System.out.println("S.No\tName\t\tAge\tBooking Status\tCurrent Status\tCoach\tBerth");
        System.out.println("---------------------------------------------------------------");
        for (Passenger p : ticket.passengers) {
            String berth = "--";
            if (p.berthNo != -1) {
                berth = p.berthNo + "/" + p.berthType;
            }
            System.out.println(p.sNo + "\t" + p.name + "\t\t" + p.age + "\t" +
                    p.bookingStatus + "\t\t" + p.currentStatus + "\t\t" +
                    p.coachNo + "\t" + berth);
        }
        System.out.println("---------------------------------------------------------------");
    }
    public static void cancelTicket(Scanner scanner, ArrayList<Coach> coaches, HashMap<Long, Ticket> allTickets) {
        System.out.print("Enter PNR number: ");
        long pnr = scanner.nextLong();
        if (!allTickets.containsKey(pnr)) {
            System.out.println("Invalid PNR! No ticket found.");
            return;
        }
        Ticket ticket = allTickets.get(pnr);
        System.out.println("\nPNR: " + ticket.pnr);
        System.out.println("-----------------------------------------------");
        for (Passenger p : ticket.passengers) {
            System.out.println(p.sNo + "\t" + p.name + "\t" + p.age + "\t" + p.bookingStatus + "\t" + p.currentStatus + "\t" + p.coachNo + "\t" + p.berthNo + "/" + p.berthType);
        }
        System.out.println("-----------------------------------------------");
        System.out.print("Enter number of passengers to cancel: ");
        int count = scanner.nextInt();
        for (int i = 0; i < count; i++) {
            System.out.print("Enter passenger serial number to cancel: ");
            int sNo = scanner.nextInt();
            boolean found = false;
            for (int j = 0; j < ticket.passengers.size(); j++) {
                Passenger p = ticket.passengers.get(j);
                if (p.sNo == sNo) {
                    Coach coach = coaches.get(p.coachNo - 1);
                    Berth releasedBerth = null;
                    boolean racSlotFreed = false;
                    if (p.berthNo != -1) {
                        releasedBerth = coach.berths.get(p.berthNo);
                        if (releasedBerth != null) {
                            releasedBerth.status = "AVL";
                            releasedBerth.passenger = null;
                            System.out.println("Berth " + releasedBerth.berthNo + " is now available.");
                        }
                        p.berthNo = -1;
                        p.berthType = "--";
                    }
                    else if (p.currentStatus.startsWith("RAC")) {
                        coach.racPassengers.remove(p);
                        racSlotFreed = true;
                    }
                    else if (p.currentStatus.startsWith("WL")) {
                        coach.waitingList.remove(p);
                    }
                    if (releasedBerth != null && !coach.racPassengers.isEmpty()) {
                        Passenger promoted = coach.racPassengers.remove(0);
                        releasedBerth.status = "CNF";
                        releasedBerth.passenger = promoted;
                        promoted.berthNo = releasedBerth.berthNo;
                        promoted.berthType = releasedBerth.berthType;
                        promoted.currentStatus = "CNF";
                        System.out.println(promoted.name + " promoted from RAC to CNF!");
                        racSlotFreed = true;
                    }
                    if (racSlotFreed && !coach.waitingList.isEmpty()) {
                        Passenger promoted = coach.waitingList.remove(0);
                        promoted.berthNo = -1;
                        promoted.berthType = "--";
                        coach.racPassengers.add(promoted);
                        promoted.currentStatus = "RAC" + coach.racPassengers.size();
                        System.out.println(promoted.name + " promoted from WL to RAC!");
                    }
                    for (int k = 0; k < coach.racPassengers.size(); k++) {
                        Passenger rp = coach.racPassengers.get(k);
                        rp.currentStatus = "RAC" + (k + 1);
                    }
                    for (int k = 0; k < coach.waitingList.size(); k++) {
                        Passenger wp = coach.waitingList.get(k);
                        wp.currentStatus = "WL" + (k + 1);
                    }
                    ticket.passengers.remove(j);
                    System.out.println("Ticket cancelled for passenger: " + p.name);
                    found = true;
                    break;
                }
            }
            if (!found) {
                System.out.println("Invalid passenger serial number!");
            }
        }
        if (ticket.passengers.isEmpty()) {
            allTickets.remove(pnr);
            System.out.println("All passengers cancelled successfully!");
            System.out.println("PNR " + pnr + " has been completely cancelled.");
        }
        else {
            System.out.println("\nUpdated ticket details:");
            for (Passenger p : ticket.passengers) {
                System.out.println(p.sNo + "\t" + p.name + "\t" + p.age + "\t" + p.bookingStatus + "\t" + p.currentStatus + "\t" + p.coachNo + "\t" + p.berthNo + "/" + p.berthType);
            }
        }
        DBHelper.syncAll(coaches, allTickets);
        scanner.nextLine();
    }
    public static void add_cabin(Scanner scanner, Coach coach) {
        System.out.print("Enter the number of cabins to be added: ");
        int c = scanner.nextInt();
        scanner.nextLine();
        int berthNo = coach.berths.size() + 1;
        String berthType;
        for (int i = 1; i <= c; i++) {
            for (int j = 1; j <= 8; j++) {
                if (j == 1 || j == 4) {
                    berthType = "LB";
                }
                else if (j == 2 || j == 5) {
                    berthType = "MB";
                }
                else if (j == 3 || j == 6) {
                    berthType = "UB";
                }
                else if (j == 8) {
                    berthType = "SU";
                }
                else {
                    berthType = "SL";
                }
                Berth b = new Berth(berthNo, berthType);
                coach.berths.put(berthNo, b);
                berthNo++;
            }
        }
        System.out.println(c + " cabins added successfully!");
        System.out.println("Total berths: " + coach.berths.size());
    }
    public static void add_coach(Scanner scanner, ArrayList<Coach> coaches) {
        System.out.print("Enter the number of coaches to be added: ");
        int n = scanner.nextInt();
        scanner.nextLine();
        if (n <= 0) {
            System.out.println("Invalid number of coaches!");
            return;
        }
        int totalBerths = 16;
        for (int i = 1; i <= n; i++) {
            Coach newCoach = new Coach();
            for (int j = 17; j <= totalBerths; j++) {
                int berthNo = j;
                String berthType;
                int position = ((j - 1) % 8) + 1;
                if (position == 1 || position == 4) {
                    berthType = "LB";
                }
                else if (position == 2 || position == 5) {
                    berthType = "MB";
                }
                else if (position == 3 || position == 6) {
                    berthType = "UB";
                }
                else if (position == 8) {
                    berthType = "SU";
                }
                else {
                    berthType = "SL";
                }
                Berth b = new Berth(berthNo, berthType);
                newCoach.berths.put(berthNo, b);
            }
            coaches.add(newCoach);
            System.out.println("Coach " + coaches.size() + " added successfully!");
            System.out.println("Total berths: " + newCoach.berths.size());
        }
    }
}