package m223.reservationssystem.Exception;

public class InvalidDateTimeException extends Exception{
    public InvalidDateTimeException(){
        super("The reservation is at the same time as another reservation or the date time is in the past.");
    }
}
