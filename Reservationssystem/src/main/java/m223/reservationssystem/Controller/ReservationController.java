package m223.reservationssystem.Controller;

import m223.reservationssystem.Model.Reservation;
import m223.reservationssystem.Model.ReservationPlain;
import m223.reservationssystem.Model.ReservationRoomTime;
import m223.reservationssystem.Model.Room;
import m223.reservationssystem.Repository.ReservationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;

import javax.xml.crypto.Data;
import java.security.InvalidKeyException;
import java.security.KeyPair;
import java.security.PrivateKey;
import java.util.*;

@Controller
public class ReservationController {
    @Autowired
    private ReservationRepository repository;

    private List<String> roomNumbers;

    private Dictionary<String, List<ReservationRoomTime>> roomReservations;

    private List<Reservation> reservations;

    public ReservationController() {
        roomNumbers = new ArrayList<>();
        reservations = repository.findAll();
        roomReservations = new Hashtable<>();
        loadRoomReservations();
    }

    private void loadRoomReservations() {
        initRoomReservations();
        for(int i = 0; i < reservations.size(); i++) {
            List<ReservationRoomTime> tempList = roomReservations.get(reservations.get(i).getRoomNumber());
            tempList.add(reservations.get(i).getReservationRoomTime());
            roomReservations.put(reservations.get(i).getRoomNumber(), tempList);
        }
    }

    private void initRoomReservations() {
        for(int i = 0; i < roomNumbers.size(); i++) {
            roomReservations.put(roomNumbers.get(i), new ArrayList<ReservationRoomTime>());
        }
    }

    public List<ReservationRoomTime> getReservations(String roomNumber) {
        try{
            return roomReservations.get(roomNumber);
        }
        catch(NullPointerException e) {
            return null;
        }
    }

    public List<ReservationRoomTime> getReservations() {
        List<ReservationRoomTime> tempList = new ArrayList<>();
        for(int i = 0; i < reservations.size(); i++) {
            tempList.add(reservations.get(i).getReservationRoomTime());
        }
        return tempList;
    }

    public List<String> getAllRoomNumbers() {
        return roomNumbers;
    }

    public Map<String, Object> createNewReservation(ReservationPlain newReservation) {

        KeyPair newKeyPair = DataHandler.generateKeyPair();
        try{
            reservations.add(new Reservation(newReservation, newKeyPair.getPrivate()));
        }catch(InvalidKeyException ignored) {
            return null;
        }
        repository.save(reservations.getLast());

        Map<String, Object> response = new HashMap<>();
        response.put("privateKey", DataHandler.getBase64FromPrivateKey(newKeyPair.getPrivate()));
        response.put("publicKey", DataHandler.getBase64FromPublicKey(newKeyPair.getPublic()));
        response.put("id", reservations.getLast().getId());
        return response;
    }

    public void updateReservation(Long id, ReservationPlain reservation) {
        Reservation updatedReservation = new Reservation(reservation);

        for(int i = 0; i < reservations.size(); i++) {
            if(reservations.get(i).getId() == id) {
                reservations.set(i, reservation);
            }
        }
    }
}
