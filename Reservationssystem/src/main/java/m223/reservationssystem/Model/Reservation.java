package m223.reservationssystem.Model;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;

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
    private String note;
    private String participantList;
    private byte[] hmac; //32 byte
}
