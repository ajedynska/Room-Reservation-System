package m223.reservationssystem.Model;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;

import java.nio.ByteBuffer;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private LocalDate reservationDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private int roomNumber;
    private byte[] note;
    private byte[] participantList;
    private byte[] hash; //32 byte


    public Reservation(long id, LocalDate reservationDate, LocalTime startTime, LocalTime endTime, int roomNumber, byte[] note, byte[] participantList) {
        this.id = id;
        this.reservationDate = reservationDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.roomNumber = roomNumber;
        this.note = note;
        this.participantList = participantList;
        this.hash = generateHash();
    }

    public Reservation() {

    }

    private byte[] generateHash() {
        byte[] allByteArray = new byte[note.length + participantList.length];

        ByteBuffer buff = ByteBuffer.wrap(allByteArray);
        buff.put(note);
        buff.put(participantList);

        byte[] combined = buff.array();

        MessageDigest digest;
        try{
            digest = MessageDigest.getInstance("SHA-256");
            return digest.digest(combined);
        }catch(NoSuchAlgorithmException e){
            e.printStackTrace();
            return null;
        }
    }
}
