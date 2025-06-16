package m223.reservationssystem.Exception;

public class ElementNotExistingException extends Exception {

    public ElementNotExistingException() {
        super("Reservation does not exist");
    }
}
