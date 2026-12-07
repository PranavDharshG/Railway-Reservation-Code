public class Passenger {
    int sNo;
    String name;
    int age;
    String berthType;
    String bookingStatus;
    String currentStatus;
    String preference;
    int berthNo;
    int coachNo;
    public Passenger(int sNo,String name,int age,String preference){
        this.sNo = sNo;
        this.name = name;
        this.age = age;
        this.preference = preference;
        this.berthType = "--";
        this.berthNo = -1;
        this.coachNo = -1;
        this.bookingStatus = "--";
        this.currentStatus = "--";
    }
}
