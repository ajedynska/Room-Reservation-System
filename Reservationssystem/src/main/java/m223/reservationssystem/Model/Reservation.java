package m223.reservationssystem.Model;
import jakarta.persistence.*;
import m223.reservationssystem.Controller.DataHandler;
import org.springframework.beans.factory.annotation.Autowired;

import javax.xml.crypto.Data;
import java.io.UnsupportedEncodingException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.Arrays;

@Entity
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String roomNumber;
    @Embedded
    private ReservationRoomTime reservationRoomTime;
    private byte[] note;
    private byte[] participantList;
    private byte[] hash; //32 byte


    public Reservation(Long id, String roomNumber, ReservationRoomTime reservationRoomTime, byte[] note, byte[] participantList, byte[] hash) {
        this.id = id;
        this.roomNumber = roomNumber;
        this.reservationRoomTime = reservationRoomTime;
        this.note = note;
        this.participantList = participantList;
        this.hash = hash;
    }

    public Reservation(ReservationPlain newReservation, PrivateKey privateKey) throws InvalidKeyException {
        this.roomNumber = newReservation.getRoomNumber();
        this.reservationRoomTime = newReservation.getReservationRoomTime();

        this.note = DataHandler.encrypt(privateKey, newReservation.getNote().getBytes(StandardCharsets.UTF_8));
        this.participantList = DataHandler.encrypt(privateKey, newReservation.getParticipantList().getBytes(StandardCharsets.UTF_8));
        this.hash = DataHandler.encrypt(privateKey, DataHandler.generateHash(newReservation.getRoomNumber(), newReservation.getReservationRoomTime(), newReservation.getNote(), newReservation.getParticipantList()));
    }

    public Reservation() {

    }

    public ReservationPlain getReservationPlain(PublicKey publicKey) {
        String note;
        String participantList;

        try{
            note = DataHandler.getStringFromBytes(DataHandler.decrypt(publicKey, this.note));
            participantList = DataHandler.getStringFromBytes(DataHandler.decrypt(publicKey, this.participantList));
        } catch (InvalidKeyException e) {
            return null;
        }
        if(checkPublicKey(publicKey, note, participantList)) {
            return new ReservationPlain(roomNumber, reservationRoomTime, note, participantList);
        }else{
            return null;
        }
    }

    public boolean checkPublicKey(PublicKey publicKey, String note, String participantList) {
        byte[] hashDecrypted;
        byte[] hashCalc;
        try{
            hashDecrypted = DataHandler.decrypt(publicKey, this.hash);
            hashCalc = DataHandler.generateHash(roomNumber, reservationRoomTime, note, participantList);
        }catch(InvalidKeyException e){
            return false;
        }
        return Arrays.equals(hashDecrypted, hashCalc);
    }

    public Long getId() {
        return id;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public ReservationRoomTime getReservationRoomTime() {
        return reservationRoomTime;
    }
}
