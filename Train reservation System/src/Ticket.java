import java.util.ArrayList;

public class Ticket {
    long pnr;
    ArrayList<Passenger> passengers = new ArrayList<>();;
    public Ticket(long pnr) {
        this.pnr = pnr;
    }
    public void addPassenger(Passenger p) {
        passengers.add(p);
    }
}