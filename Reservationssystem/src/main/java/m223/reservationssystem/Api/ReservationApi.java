package m223.reservationssystem.Api;

import jakarta.websocket.server.PathParam;
import m223.reservationssystem.Controller.ReservationController;
import m223.reservationssystem.Model.ReservationPlain;
import m223.reservationssystem.Model.ReservationRoomTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.InvalidKeyException;
import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/api/reservation")
public class ReservationApi {

    @Autowired
    private ReservationController controller;

    @GetMapping("/room/{number}")
    public List<ReservationRoomTime> getRoomReservationsId(@PathVariable String number) {
        if(controller.getReservations(number) != null) {
            return controller.getReservations(number);
        }else {
            throw  new ResponseStatusException(HttpStatus.NOT_FOUND, "Room not found");
        }
    }

    @GetMapping("/room/all")
    public List<ReservationRoomTime> getAllRoomReservations() {
        return controller.getReservations();
    }

    @GetMapping("/roomNumbers/all")
    public List<String> getAllRoomNumbers() {
        return controller.getAllRoomNumbers();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> createNewReservation(@RequestBody ReservationPlain newReservation) {
        return controller.createNewReservation(newReservation);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public void updateReservation(@RequestBody ReservationPlain newReservation, @RequestBody String privateKey, @PathVariable String id) {

        try{
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Reservation not found");
        }
        catch (InvalidKeyException e){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid key");
        }
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public void deleteReservation(@RequestBody String privateKey, @PathVariable String id) {
        try{
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Reservation not found");
        }
        catch (InvalidKeyException e){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid key");
        }
    }

    @PostMapping("/get/all")
    public List<ReservationPlain> getAllReservations(@RequestBody String privateKey) {

    }

    @PostMapping("/get/{id}")
    public List<ReservationPlain> getAllReservations(@RequestBody String privateKey, @PathVariable String id) {
        try{
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Reservation not found");
        }
        catch (InvalidKeyException e){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid key");
        }
    }
}
