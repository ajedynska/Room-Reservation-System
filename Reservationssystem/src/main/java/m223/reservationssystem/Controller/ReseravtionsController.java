package m223.reservationssystem.Controller;

import m223.reservationssystem.Model.Reservation;
import m223.reservationssystem.Model.ReservationRoomTime;
import m223.reservationssystem.Repository.ReservationRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import java.util.Dictionary;
import java.util.Hashtable;
import java.util.List;

@Controller
public class ReseravtionsController {
    @Autowired
    private ReservationRepo repository;

    private Dictionary<Integer, List<ReservationRoomTime>> roomReservations = new Hashtable<>();

    private List<Reservation> reservations = repository.findAll();

    public ReseravtionsController() {

    }

    private void loadRoomReservations() {
        for(int i = 0; i < reservations.size(); i++) {
            roomReservations.put(reservations.get(i).getReservationRoomTime().getRoomNumber(), );
        }
    }

    private void checkIfEntryExists() {
        while(roomReservations.keys().hasMoreElements()) {
            if(roomReservations.get(roomReservations.keys().nextElement()) == ) {

            }
        }
    }
}
