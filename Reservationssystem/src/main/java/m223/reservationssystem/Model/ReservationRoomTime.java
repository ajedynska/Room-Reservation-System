package m223.reservationssystem.Model;

import m223.reservationssystem.Controller.DataHandler;

import java.nio.ByteBuffer;
import java.time.LocalDate;
import java.time.LocalTime;

public class ReservationRoomTime {

    private LocalDate reservationDate;
    private LocalTime startTime;
    private LocalTime endTime;

    public ReservationRoomTime(LocalDate reservationDate, LocalTime startTime, LocalTime endTime) {
        this.reservationDate = reservationDate;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public ReservationRoomTime(){

    }

    @Override
    public String toString(){
        return "Date: " + getReservationDateToString() + ", Start Time: " + getStartTimeToString() + ", End Time:  " + getEndTimeToString();
    }

    public byte[] getBytes() {
        byte[] allByteArray = new byte[DataHandler.getBytesFromString(getReservationDateToString()).length + DataHandler.getBytesFromString(getStartTimeToString()).length + DataHandler.getBytesFromString(getEndTimeToString()).length];
        ByteBuffer buff = ByteBuffer.wrap(allByteArray);
        buff.put(DataHandler.getBytesFromString(getReservationDateToString()));
        buff.put(DataHandler.getBytesFromString(getStartTimeToString()));
        buff.put(DataHandler.getBytesFromString(getEndTimeToString()));

        return buff.array();
    }

    public String getReservationDateToString() {
        return reservationDate.format(DataHandler.patternDate);
    }

    public String getStartTimeToString() {
        return startTime.format(DataHandler.patternTime);
    }

    public String getEndTimeToString() {
        return endTime.format(DataHandler.patternTime);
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
