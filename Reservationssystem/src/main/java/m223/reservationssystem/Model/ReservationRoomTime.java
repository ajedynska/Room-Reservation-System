package m223.reservationssystem.Model;

import com.fasterxml.jackson.annotation.JsonFormat;
import m223.reservationssystem.Controller.DataHandler;

import java.nio.ByteBuffer;
import java.time.LocalDate;
import java.time.LocalTime;


public class ReservationRoomTime {

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate reservationDate;

    @JsonFormat(pattern = "HH:mm:ss")
    private LocalTime startTime;

    @JsonFormat(pattern = "HH:mm:ss")
    private LocalTime endTime;

    public ReservationRoomTime(LocalDate reservationDate, LocalTime startTime, LocalTime endTime) {
        this.reservationDate = reservationDate;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public ReservationRoomTime(){

    }

    public boolean checkIfTimeCorrect(){
        return startTime.isBefore(endTime);
    }

    public boolean checkIfInFuture(){
        if(reservationDate.isAfter(LocalDate.now())){
            return true;
        }else if(reservationDate.isEqual(LocalDate.now())){
            return startTime.isAfter(LocalTime.now());
        }else{
            return false;
        }
    }

    public boolean checkIfSimultaneously(ReservationRoomTime reservationRoomTime){
//        return ((startTime.isAfter(reservationRoomTime.startTime) || startTime.equals(reservationRoomTime.startTime)) &&
//                (startTime.isBefore(reservationRoomTime.endTime)) || startTime.equals(reservationRoomTime.endTime)) ||
//                (endTime.isAfter(reservationRoomTime.startTime) && endTime.isBefore(reservationRoomTime.endTime));
        //return(startTime.isBefore(reservationRoomTime.startTime) && startTime.isAfter(reservationRoomTime.endTime));
        return false;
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
