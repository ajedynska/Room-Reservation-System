package m223.reservationssystem.Model;
import jakarta.persistence.*;
import m223.reservationssystem.Controller.DataHandler;
import m223.reservationssystem.Exception.*;

import java.security.*;


@Entity
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String roomNumber;
    @Embedded
    private ReservationRoomTime reservationRoomTime;
    private byte[] note; //max 244 byte
    @Column(name="participantList")
    private byte[] participantList; //max 244 byte
    private byte[] hash; //exact 32 byte


    public Reservation(Long id, String roomNumber, ReservationRoomTime reservationRoomTime, byte[] note, byte[] participantList, byte[] hash) {
        this.id = id;
        this.roomNumber = roomNumber;
        this.reservationRoomTime = reservationRoomTime;
        this.note = note;
        this.participantList = participantList;
        this.hash = hash;
    }

    public Reservation(ReservationPlain newReservation, PrivateKey privateKey) throws InvalidKeyException, NotSupportedInput {
        this.roomNumber = newReservation.getRoomNumber();
        this.reservationRoomTime = newReservation.getReservationRoomTime();

        this.note = DataHandler.encrypt(privateKey, DataHandler.getBytesFromStringWithChecking(newReservation.getNote()));
        this.participantList = DataHandler.encrypt(privateKey, DataHandler.getBytesFromStringWithChecking(newReservation.getParticipantList()));
        byte[] hashCurrent = DataHandler.generateHash(newReservation.getRoomNumber(),
                newReservation.getReservationRoomTime(), newReservation.getNote(), newReservation.getParticipantList());
        this.hash = DataHandler.encrypt(privateKey, hashCurrent);
    }

    public Reservation() {

    }

    public ReservationPlain getReservationPlain(PublicKey publicKey) {
        String note;
        String participantList;

        try{
            note = DataHandler.getStringFromBytes(DataHandler.decrypt(publicKey, this.note));
            participantList = DataHandler.getStringFromBytes(DataHandler.decrypt(publicKey, this.participantList));
            return new ReservationPlain(roomNumber, reservationRoomTime, note, participantList);
        }catch(InvalidKeyException ignored) {
            note = "!!!!invalid key!!!!";
            participantList = "!!!!invalid key!!!!";
            return new ReservationPlain(roomNumber, reservationRoomTime, note, participantList);
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public ReservationRoomTime getReservationRoomTime() {
        return reservationRoomTime;
    }

    public byte[] getHash() {
        return hash;
    }
}
