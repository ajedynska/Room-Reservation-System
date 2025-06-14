package m223.reservationssystem.Model;

import java.time.LocalDate;
import java.time.LocalTime;

public class ReservationRoomTime {
    private int roomNumber;
    private LocalDate reservationDate;
    private LocalTime startTime;
    private LocalTime endTime;

    public ReservationRoomTime(int roomNumber, LocalDate reservationDate, LocalTime startTime, LocalTime endTime) {
        this.roomNumber = roomNumber;
        this.reservationDate = reservationDate;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public ReservationRoomTime(){

    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public LocalDate getReservationDate() {
        return reservationDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }
}
