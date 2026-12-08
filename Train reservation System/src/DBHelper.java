import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;

public class DBHelper {
    private static final String URL = "jdbc:mysql://localhost:3306/train_reservation";
    private static final String USER = "root";
    private static final String PASSWORD = "Cj7qwerty@1009";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void loadData(ArrayList<Coach> coaches, HashMap<Long, Ticket> allTickets) {
        coaches.clear();
        allTickets.clear();

        try (Connection conn = getConnection()) {
            Statement stmt = conn.createStatement();
            ResultSet rsCoaches = stmt.executeQuery("SELECT * FROM coaches ORDER BY coach_no ASC");
            while (rsCoaches.next()) {
                Coach c = new Coach();
                c.berths.clear();
                coaches.add(c);
            }
            ResultSet rsBerths = stmt.executeQuery("SELECT * FROM berths ORDER BY coach_no, berth_no ASC");
            while (rsBerths.next()) {
                int coachNo = rsBerths.getInt("coach_no");
                int berthNo = rsBerths.getInt("berth_no");
                String berthType = rsBerths.getString("berth_type");
                String status = rsBerths.getString("status");

                Berth b = new Berth(berthNo, berthType);
                b.status = status;
                coaches.get(coachNo - 1).berths.put(berthNo, b);
            }

            ResultSet rsTickets = stmt.executeQuery("SELECT * FROM tickets");
            while (rsTickets.next()) {
                long pnr = rsTickets.getLong("pnr");
                allTickets.put(pnr, new Ticket(pnr));
            }

            ResultSet rsPass = stmt.executeQuery("SELECT * FROM passengers ORDER BY id ASC");
            while (rsPass.next()) {
                long pnr = rsPass.getLong("pnr");
                int sNo = rsPass.getInt("s_no");
                String name = rsPass.getString("name");
                int age = rsPass.getInt("age");
                String pref = rsPass.getString("preference");

                Passenger p = new Passenger(sNo, name, age, pref);
                p.bookingStatus = rsPass.getString("booking_status");
                p.currentStatus = rsPass.getString("current_status");
                p.coachNo = rsPass.getInt("coach_no");
                p.berthNo = rsPass.getInt("berth_no");
                p.berthType = rsPass.getString("berth_type");

                Ticket t = allTickets.get(pnr);
                if (t != null) t.addPassenger(p);

                Coach coach = coaches.get(p.coachNo - 1);
                if (p.currentStatus.equals("CNF") && p.berthNo != -1) {
                    coach.berths.get(p.berthNo).passenger = p;
                } else if (p.currentStatus.startsWith("RAC")) {
                    coach.racPassengers.add(p);
                } else if (p.currentStatus.startsWith("WL")) {
                    coach.waitingList.add(p);
                }
            }
            System.out.println("Database connected & loaded successfully!");
        } catch (SQLException e) {
            System.out.println("Error loading data: " + e.getMessage());
        }
    }

    public static void saveBooking(Ticket ticket, ArrayList<Coach> coaches) {
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try {
                PreparedStatement psTicket = conn.prepareStatement("INSERT INTO tickets (pnr) VALUES (?)");
                psTicket.setLong(1, ticket.pnr);
                psTicket.executeUpdate();

                PreparedStatement psPass = conn.prepareStatement("INSERT INTO passengers (pnr, s_no, name, age, preference, booking_status, current_status, coach_no, berth_no, berth_type) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)");
                PreparedStatement psBerth = conn.prepareStatement("UPDATE berths SET status = 'CNF' WHERE coach_no = ? AND berth_no = ?");

                for (Passenger p : ticket.passengers) {
                    psPass.setLong(1, ticket.pnr);
                    psPass.setInt(2, p.sNo);
                    psPass.setString(3, p.name);
                    psPass.setInt(4, p.age);
                    psPass.setString(5, p.preference);
                    psPass.setString(6, p.bookingStatus);
                    psPass.setString(7, p.currentStatus);
                    psPass.setInt(8, p.coachNo);
                    psPass.setInt(9, p.berthNo);
                    psPass.setString(10, p.berthType);
                    psPass.addBatch();

                    if (p.berthNo != -1) {
                        psBerth.setInt(1, p.coachNo);
                        psBerth.setInt(2, p.berthNo);
                        psBerth.addBatch();
                    }
                }
                psPass.executeBatch();
                psBerth.executeBatch();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.out.println("Error saving booking: " + e.getMessage());
        }
    }

    public static void syncAll(ArrayList<Coach> coaches, HashMap<Long, Ticket> allTickets) {
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try {
                Statement stmt = conn.createStatement();
                stmt.executeUpdate("DELETE FROM passengers");
                stmt.executeUpdate("DELETE FROM tickets");
                stmt.executeUpdate("DELETE FROM berths");
                stmt.executeUpdate("DELETE FROM coaches");

                PreparedStatement psCoach = conn.prepareStatement("INSERT INTO coaches (coach_no, total_berths) VALUES (?, ?)");
                PreparedStatement psBerth = conn.prepareStatement("INSERT INTO berths (coach_no, berth_no, berth_type, status) VALUES (?, ?, ?, ?)");

                for (int i = 0; i < coaches.size(); i++) {
                    int coachNo = i + 1;
                    Coach c = coaches.get(i);
                    psCoach.setInt(1, coachNo);
                    psCoach.setInt(2, c.berths.size());
                    psCoach.addBatch();

                    for (Berth b : c.berths.values()) {
                        psBerth.setInt(1, coachNo);
                        psBerth.setInt(2, b.berthNo);
                        psBerth.setString(3, b.berthType);
                        psBerth.setString(4, b.status);
                        psBerth.addBatch();
                    }
                }
                psCoach.executeBatch();
                psBerth.executeBatch();

                PreparedStatement psTicket = conn.prepareStatement("INSERT INTO tickets (pnr) VALUES (?)");
                PreparedStatement psPass = conn.prepareStatement("INSERT INTO passengers (pnr, s_no, name, age, preference, booking_status, current_status, coach_no, berth_no, berth_type) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)");

                for (Ticket t : allTickets.values()) {
                    psTicket.setLong(1, t.pnr);
                    psTicket.addBatch();

                    for (Passenger p : t.passengers) {
                        psPass.setLong(1, t.pnr);
                        psPass.setInt(2, p.sNo);
                        psPass.setString(3, p.name);
                        psPass.setInt(4, p.age);
                        psPass.setString(5, p.preference);
                        psPass.setString(6, p.bookingStatus);
                        psPass.setString(7, p.currentStatus);
                        psPass.setInt(8, p.coachNo);
                        psPass.setInt(9, p.berthNo);
                        psPass.setString(10, p.berthType);
                        psPass.addBatch();
                    }
                }
                psTicket.executeBatch();
                psPass.executeBatch();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.out.println("Error syncing database: " + e.getMessage());
        }
    }
}