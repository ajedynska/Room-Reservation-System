package m223.reservationssystem.Model;

import jakarta.persistence.Embedded;

public class ReservationPlain {
    private String roomNumber;
    private ReservationRoomTime reservationRoomTime;
    private String note;
    private String participantList;

    public ReservationPlain(String roomNumber, ReservationRoomTime reservationRoomTime, String note, String participantList) {
        this.roomNumber = roomNumber;
        this.reservationRoomTime = reservationRoomTime;
        this.note = note;
        this.participantList = participantList;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public ReservationRoomTime getReservationRoomTime() {
        return reservationRoomTime;
    }

    public String getNote() {
        return note;
    }

    public String getParticipantList() {
        return participantList;
    }
}
