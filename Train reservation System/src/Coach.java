import java.util.ArrayList;
import java.util.HashMap;

public class Coach {
    HashMap<Integer,Berth> berths = new HashMap<>();
    ArrayList<Passenger> racPassengers = new ArrayList<>();
    ArrayList<Passenger> waitingList = new ArrayList<>();
    HashMap<Long, Ticket> tickets = new HashMap<>();
    public Coach(){
        int berthNo;
        String berthType;
        int n = 1;
        for(int i=1;i<=16;i++){
            berthNo = i;
            if(i==1 || i==4 || i==9 || i==12){
                berthType="LB";
            }
            else if(i==2 || i==5 || i==10 || i==13){
                berthType="MB";
            }
            else if(i==3 || i== 6 || i== 11 || i==14){
                berthType="UB";
            }
            else if(i==8 || i==16){
                berthType="SU";
            }
            else{
                berthType="SL";
            }
            Berth b = new Berth(berthNo, berthType);
            berths.put(berthNo, b);
        }
    }
}