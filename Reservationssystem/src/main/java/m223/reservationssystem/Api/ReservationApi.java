package m223.reservationssystem.Api;

import m223.reservationssystem.Controller.ReservationController;
import m223.reservationssystem.Exception.*;
import m223.reservationssystem.Model.*;
import m223.reservationssystem.Model.Wrapper.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.InvalidKeyException;
import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/api/")
public class ReservationApi {

    @Autowired
    private ReservationController controller;

    @GetMapping("room/{number}") //works fine
    public List<ReservationRoomTimeWithId> getRoomReservationsNumber(@PathVariable String number)  {
        try {
            return controller.getReservationsRoom(number);
        }catch (RoomNotExistingException e){
            throw  new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @GetMapping("room/all") //works fine
    public List<ReservationRoomTimeWithId> getAllRoomReservations() {
        return controller.getReservationsRoom();
    }

    @GetMapping("room/numbers/all") //works fine
    public List<String> getAllRoomNumbers() {
        return controller.getAllRoomNumbers();
    }

    @GetMapping("key/create")
    public Map<String, Object> createKeyPair() {
        return controller.createKeyPair();
    }

    @PostMapping("key/calculate")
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
        }catch(NotSupportedInput | InvalidDateTimeException e){
            throw  new ResponseStatusException(HttpStatus.FORBIDDEN, e.getMessage());
        }catch(RoomNotExistingException e){
            throw  new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }

    }

    @PostMapping("reservation/createWithPrivateKey")
    public Map<String, Object> createNewReservation(@RequestBody ReservationPlainWithKey newReservationWithKey) {
        try{
            return controller.createNewReservation(newReservationWithKey.getReservationPlain(), newReservationWithKey.getKey());
        }catch(NotSupportedInput | InvalidDateTimeException e){
            throw  new ResponseStatusException(HttpStatus.FORBIDDEN, e.getMessage());
        }catch(RoomNotExistingException e){
            throw  new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }catch (InvalidKeyException e){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid key");
        }
    }

    @PutMapping("reservation/{id}")
    @ResponseStatus(HttpStatus.OK)
    public void updateReservation(@PathVariable String id, @RequestBody ReservationPlainWithKey updateReservationKey) {

        try{
            controller.updateReservation(id, updateReservationKey.getKey(), updateReservationKey.getReservationPlain());
        }
        catch (InvalidKeyException e){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid key");
        }
        catch(RoomNotExistingException | ElementNotExistingException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }catch (NotSupportedInput | NoAccessException | InvalidDateTimeException e){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, e.getMessage());
        }
    }

    @DeleteMapping("reservation/{id}")
    @ResponseStatus(HttpStatus.OK) //Works, does it crash with the wrong key?
    public void deleteReservation(@PathVariable String id, @RequestBody String privateKey) {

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

    @PostMapping("reservation/get/all") //works
    public List<Map<String, Object>> getReservations(@RequestBody String publicKey) {
        try{
            return controller.getReservation(publicKey);
        }catch (InvalidKeyException e){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid key");
        }
    }

    @PostMapping("reservation/get/{id}") //works
    public ReservationPlain getReservations(@PathVariable String id, @RequestBody String publicKey) {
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
}
