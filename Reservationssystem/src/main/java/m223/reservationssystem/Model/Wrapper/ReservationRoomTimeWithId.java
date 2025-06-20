package m223.reservationssystem.Model.Wrapper;

import m223.reservationssystem.Model.ReservationRoomTime;

public class ReservationRoomTimeWithId {
    private Long id;

    private String roomNumber;

    private ReservationRoomTime reservationRoomTime;

    public ReservationRoomTimeWithId(Long id, String roomNumber, ReservationRoomTime reservationRoomTime) {
        this.id = id;
        this.roomNumber = roomNumber;
        this.reservationRoomTime = reservationRoomTime;
    }

    public Long getId(){
        return id;
    }

    public String getRoomNumber(){
        return roomNumber;
    }

    public ReservationRoomTime getReservationRoomTime() {
        return reservationRoomTime;
    }
}
