package m223.reservationssystem.Model.Wrapper;

import m223.reservationssystem.Model.ReservationPlain;

public class ReservationPlainWithKey {
    private ReservationPlain reservationPlain;
    private String key;

    public ReservationPlainWithKey(ReservationPlain reservationPlain, String key) {
        this.reservationPlain = reservationPlain;
        this.key = key;
    }

    public ReservationPlain getReservationPlain() {
        return reservationPlain;
    }

    public String getKey(){
        return key;
    }
}
