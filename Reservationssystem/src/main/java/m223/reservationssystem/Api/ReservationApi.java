package m223.reservationssystem.Api;

import m223.reservationssystem.Controller.ReservationController;
import m223.reservationssystem.Exception.ElementNotExistingException;
import m223.reservationssystem.Exception.NoAccessException;
import m223.reservationssystem.Exception.NotSupportedInput;
import m223.reservationssystem.Exception.RoomNotExistingException;
import m223.reservationssystem.Model.Reservation;
import m223.reservationssystem.Model.ReservationPlain;
import m223.reservationssystem.Model.ReservationRoomTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.InvalidKeyException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/api")
public class ReservationApi {

    @Autowired
    private ReservationController controller;

    @GetMapping("/room/{number}") //works fine
    public List<ReservationRoomTime> getRoomReservationsNumber(@PathVariable String number)  {
        if(controller.getReservationsRoom(number) != null) {
            return controller.getReservationsRoom(number);
        }else {
            throw  new ResponseStatusException(HttpStatus.NOT_FOUND, "Room not found");
        }
    }

    @GetMapping("/room/all") //works fine
    public List<ReservationRoomTime> getAllRoomReservations() {
        return controller.getReservationsRoom();
    }

    @GetMapping("/room/numbers/all") //works fine
    public List<String> getAllRoomNumbers() {
        return controller.getAllRoomNumbers();
    }

    @GetMapping("/key/create")
    public Map<String, Object> createKeyPair() {
        return controller.createKeyPair();
    }

    @PostMapping("/key/calculate")
    public String getPublicKeyFromPrivateKey(@RequestBody String privateKey) {
        try{
            return controller.getPublicKeyFromPrivateKey(privateKey);
        }catch(InvalidKeyException e){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid private key");
        }
    }

    @PostMapping("/reservation/create")
    @ResponseStatus(HttpStatus.CREATED) //works fine
    public Map<String, Object> createNewReservation(@RequestBody ReservationPlain newReservation) {
        try{
            return controller.createNewReservation(newReservation);
        }catch(NotSupportedInput e){
            throw  new ResponseStatusException(HttpStatus.FORBIDDEN, e.getMessage());
        }catch(RoomNotExistingException e){
            throw  new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }

    }

    @PostMapping("/reservation/createWithPrivateKey")
    public Map<String, Object> createNewReservation(@RequestBody ReservationPlain newReservation, @RequestBody String privateKey){
        try{
            return controller.createNewReservation(newReservation, privateKey);
        }catch(NotSupportedInput e){
            throw  new ResponseStatusException(HttpStatus.FORBIDDEN, e.getMessage());
        }catch(RoomNotExistingException e){
            throw  new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }catch (InvalidKeyException e){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid key");
        }
    }

    @PutMapping("/reservation/{id}")
    @ResponseStatus(HttpStatus.OK)
    public void updateReservation(@RequestBody ReservationPlain updateReservation, @RequestBody String privateKey, @PathVariable String id) {

        try{
            controller.updateReservation(id, privateKey, updateReservation);
        }
        catch (InvalidKeyException e){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid key");
        }
        catch(RoomNotExistingException | ElementNotExistingException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }catch (NotSupportedInput | NoAccessException e){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, e.getMessage());
        }
    }

    @DeleteMapping("/reservation/{id}")
    @ResponseStatus(HttpStatus.OK) //Works, does it crash with the wrong key?
    public void deleteReservation(@RequestBody String privateKey, @PathVariable String id) {

        try{
            controller.deleteReservation(id, privateKey);
        }
        catch (InvalidKeyException e){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid key");
        } catch (NoAccessException e) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, e.getMessage());
        } catch (ElementNotExistingException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @PostMapping("/reservation/get/all") //works
    public List<ReservationPlain> getReservations(@RequestBody String publicKey) {
        try{
            return controller.getReservation(publicKey);
        }catch (InvalidKeyException e){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid key");
        }
    }

    @PostMapping("/reservation/get/{id}") //works
    public ReservationPlain getReservations(@RequestBody String publicKey, @PathVariable String id) {
        try{
            return controller.getReservation(id, publicKey);
        }
        catch (InvalidKeyException e){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid key");
        } catch (NoAccessException e) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, e.getMessage());
        } catch (ElementNotExistingException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @GetMapping("/reservation/all")
    public List<Map<String, Object>> getAllReservations() {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Reservation r : controller.getAllReservations()) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", r.getId());
            map.put("roomNumber", r.getRoomNumber());
            map.put("reservationRoomTime", r.getReservationRoomTime());
            result.add(map);
        }
        return result;
    }
}
