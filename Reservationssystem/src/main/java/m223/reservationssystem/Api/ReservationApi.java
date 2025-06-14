package m223.reservationssystem.Api;

import m223.reservationssystem.Controller.ReseravtionsController;
import m223.reservationssystem.Model.Reservation;
import m223.reservationssystem.Repository.ReservationRepo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reservation")
public class ReservationApi {

    @Autowired
    private ReseravtionsController controller;

    @GetMapping("/room/{id}")
    public List<Reservation> getRoomReservationsId(@PathVariable int number) {

    }
}
