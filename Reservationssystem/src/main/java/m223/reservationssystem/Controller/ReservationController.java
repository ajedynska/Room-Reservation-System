package m223.reservationssystem.Controller;

import m223.reservationssystem.Exception.ElementNotExistingException;
import m223.reservationssystem.Exception.NoAccessException;
import m223.reservationssystem.Exception.NotSupportedInput;
import m223.reservationssystem.Exception.RoomNotExistingException;
import m223.reservationssystem.Model.Reservation;
import m223.reservationssystem.Model.ReservationPlain;
import m223.reservationssystem.Model.ReservationRoomTime;
import m223.reservationssystem.Repository.ReservationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import java.security.*;
import java.util.*;

@Controller
public class ReservationController {

    private ReservationRepository repository;

    private List<String> roomNumbers;

    private Dictionary<String, List<ReservationRoomTime>> roomReservationsHashmap;

    private List<Reservation> reservations;

    @Autowired
    public ReservationController(ReservationRepository repository) {
        this.repository = repository;

        this.roomNumbers = new ArrayList<>();
        roomNumbers.add("101");
        roomNumbers.add("202");
        roomNumbers.add("303");

        this.reservations = repository.findAll();
        this.roomReservationsHashmap = new Hashtable<>();
    }

    //Start CRUD API

    public List<ReservationRoomTime> getReservationsRoom(String roomNumber) throws RoomNotExistingException {
        if(roomNumber == null || !checkRoomExists(roomNumber)) {
            throw new RoomNotExistingException();
        }
        List<ReservationRoomTime> currentRoomTimeList = roomReservationsHashmap.get(roomNumber);
        if(currentRoomTimeList == null) {
            if(createEntryForRoomNumber(roomNumber)) {
                loadRoomNumberIntoEntry(roomNumber);
                currentRoomTimeList = roomReservationsHashmap.get(roomNumber);
                if(currentRoomTimeList == null) {
                    currentRoomTimeList = new ArrayList<>();
                }
            }
        }

        return currentRoomTimeList;
    }

    public List<ReservationRoomTime> getReservationsRoom() {
        List<ReservationRoomTime> tempList = new ArrayList<>();
        for(int i = 0; i < reservations.size(); i++) {
            tempList.add(reservations.get(i).getReservationRoomTime());
        }
        return tempList;
    }

    public List<String> getAllRoomNumbers() {
        return roomNumbers;
    }

    public String getPublicKeyFromPrivateKey(String privateKeyStr) throws InvalidKeyException {
        PrivateKey privateKey = DataHandler.getPrivateKeyFromBase64(privateKeyStr);
        PublicKey publicKey = DataHandler.calculatePublicKey(privateKey);
        return DataHandler.getBase64FromKey(publicKey);
    }

    public Map<String, Object> createKeyPair(){
        KeyPair keyPair = DataHandler.generateKeyPair();
        Map<String, Object> keyMap = new HashMap<>();
        keyMap.put("privateKey", DataHandler.getBase64FromKey(keyPair.getPrivate()));
        keyMap.put("publicKey", DataHandler.getBase64FromKey(keyPair.getPublic()));
        return keyMap;
    }

    public Map<String, Object> createNewReservation(ReservationPlain newReservation) throws RoomNotExistingException, NotSupportedInput {
        try{
            return createNewReservation(newReservation, DataHandler.generateKeyPair());
        }catch(InvalidKeyException ignored){return null;  }
    }

    public Map<String, Object> createNewReservation(ReservationPlain newReservation, String privateKeyStr) throws RoomNotExistingException, NotSupportedInput, InvalidKeyException {
        PrivateKey privateKey = DataHandler.getPrivateKeyFromBase64(privateKeyStr);
        PublicKey publicKey = DataHandler.calculatePublicKey(privateKey);
        KeyPair keyPair = new KeyPair(publicKey, privateKey);
        return createNewReservation(newReservation, keyPair);
    }

    private Map<String, Object> createNewReservation(ReservationPlain newReservation, KeyPair currentKeyPair) throws RoomNotExistingException, NotSupportedInput, InvalidKeyException {
        checkIfReservationIsValid(newReservation);
        try{
            reservations.add(new Reservation(newReservation, currentKeyPair.getPrivate()));
        }catch(InvalidKeyException ignored) {
            return null;
        }
        repository.save(reservations.getLast());

        Map<String, Object> response = new HashMap<>();
        response.put("privateKey", DataHandler.getBase64FromKey(currentKeyPair.getPrivate()));
        response.put("publicKey", DataHandler.getBase64FromKey(currentKeyPair.getPublic()));
        response.put("id", reservations.getLast().getId());
        return response;
    }

    public void updateReservation(String idStr, String privateKeyStr, ReservationPlain reservation) throws RoomNotExistingException, InvalidKeyException, ElementNotExistingException, NoAccessException, NotSupportedInput {
        checkIfReservationIsValid(reservation);
        PrivateKey privateKey = DataHandler.getPrivateKeyFromBase64(privateKeyStr);
        Long id;
        try{
            id = Long.parseLong(idStr);
        } catch (NumberFormatException e) {
            throw new ElementNotExistingException();
        }

        Reservation oldReservation;
        try{
            oldReservation = repository.findById(id).get();

        }catch(NoSuchElementException e) {
            throw new ElementNotExistingException();
        }

        if(!DataHandler.checkPrivateKey(privateKey, oldReservation)) {throw new NoAccessException();}

        Reservation updatedReservation = new Reservation(reservation, privateKey);
        updatedReservation.setId(oldReservation.getId());

        reservations.set(getReservationIndexById(id), updatedReservation);
    }


    public void deleteReservation(String idStr, String privateKeyStr) throws InvalidKeyException, NoAccessException, ElementNotExistingException {

        Reservation reservation;
        try{
            Long id = Long.parseLong(idStr);
            PrivateKey privateKey = DataHandler.getPrivateKeyFromBase64(privateKeyStr);

            reservation = repository.findById(id).get();
            if(DataHandler.checkPrivateKey(privateKey, reservation)){
                reservations.remove(getReservationIndexById(id));
                repository.delete(reservation);
            }else{
                throw new NoAccessException();
            }
        }catch(NoSuchElementException e) {
            throw new ElementNotExistingException();
        }
    }

    public List<Map<String, Object>> getReservation(String publicKeyStr) throws InvalidKeyException {
        PublicKey publicKey;
        try{
            publicKey = DataHandler.getPublicKeyFromBase64(publicKeyStr);
        }catch(InvalidKeyException e) {throw new InvalidKeyException();}

        List<Map<String, Object>> reservationsReadable = new ArrayList<>();
        for(Reservation reservation : reservations) {
            ReservationPlain currentReservation = reservation.getReservationPlain(publicKey);
            if(DataHandler.checkPublicKey(publicKey, currentReservation, reservation.getHash())) {
                Map<String, Object> map = new HashMap<>();
                map.put("id", reservation.getId());
                map.put("reservation", currentReservation);
                reservationsReadable.add(map);
            }
        }
        return reservationsReadable;
    }

    public ReservationPlain getReservation(String idStr, String publicKeyStr) throws NoAccessException, ElementNotExistingException, InvalidKeyException {

        Long id;
        PublicKey publicKey;
        try{
            id = Long.parseLong(idStr);
            publicKey = DataHandler.getPublicKeyFromBase64(publicKeyStr);
        }catch(InvalidKeyException e) {throw new InvalidKeyException();}
        catch(NumberFormatException e) {throw new ElementNotExistingException();}

        int index = getReservationIndexById(id);
        if(index == -1){
            throw new ElementNotExistingException();
        }
        Reservation reservation = reservations.get(index);
        ReservationPlain currentReservation = reservation.getReservationPlain(publicKey);
        if(!DataHandler.checkPublicKey(publicKey, currentReservation, reservation.getHash())) {
            throw new NoAccessException();
        }
        return currentReservation;
    }

    //End CRUD API

    private boolean createEntryForRoomNumber(String roomNumber) {
        for(int i = 0; i < reservations.size(); i++) {
            if(reservations.get(i).getRoomNumber().equals(roomNumber)) {
                roomReservationsHashmap.put(roomNumber, new ArrayList<>());
                return true;
            }
        }
        return false;
    }

    private void loadRoomNumberIntoEntry(String roomNumber) {
        for(int i = 0; i < reservations.size(); i++) {
            if(reservations.get(i).getRoomNumber().equals(roomNumber)) {
                List<ReservationRoomTime> tempList = roomReservationsHashmap.get(reservations.get(i).getRoomNumber());
                tempList.add(reservations.get(i).getReservationRoomTime());
                roomReservationsHashmap.put(reservations.get(i).getRoomNumber(), tempList);
            }
        }
    }

    private boolean checkIfRoomIsReserved(ReservationPlain reservation){
        try{
            for(int i = 0; i < getReservationsRoom(reservation.getRoomNumber()).size(); i++){
                if(getReservationsRoom(reservation.getRoomNumber()).get(i).checkIfSimultaneously(reservation.getReservationRoomTime())){
                    return false;
                }
            }
        }catch(RoomNotExistingException ignored) {
        }

        return true;
    }

    private void checkIfReservationIsValid(ReservationPlain reservationPlain) throws NotSupportedInput, RoomNotExistingException {
        if(!checkRoomExists(reservationPlain.getRoomNumber())) {
            throw new RoomNotExistingException();
        }
        if(!checkIfRoomIsReserved(reservationPlain)) {
            throw new NotSupportedInput();
        }
        if(!reservationPlain.getReservationRoomTime().checkIfTimeCorrect() || !reservationPlain.getReservationRoomTime().checkIfInFuture()){
            throw new NotSupportedInput();
        }
    }

    public boolean checkRoomExists(String roomNumber) {
        for(String s : roomNumbers) {
            if(s.equals(roomNumber)) {
                return true;
            }
        }
        return false;
    }

    public int getReservationIndexById(Long id) {
        for(int i = 0; i < reservations.size(); i++) {
            if(reservations.get(i).getId().equals(id)) {
                return i;
            }
        }
        return -1;
    }

    public List<Reservation> getAllReservations() {
        return reservations;
    }
}
