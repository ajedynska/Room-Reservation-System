package m223.reservationssystem.Exception;

public class NoAccessException extends Exception {

    public NoAccessException() {
        super("No access to this reservation");
    }
}
