package m223.reservationssystem.Exception;

public class RoomNotExistingException extends Exception {

    public RoomNotExistingException() {
        super("Room does not exist");
    }
}
