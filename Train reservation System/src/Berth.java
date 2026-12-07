public class Berth {
    int berthNo;
    String berthType;
    String status;
    Passenger passenger;
    public Berth(int berthNo, String berthType){
        this.berthNo = berthNo;
        this.berthType = berthType;
        this.status = "AVL";
        this.passenger = null;
    }
}