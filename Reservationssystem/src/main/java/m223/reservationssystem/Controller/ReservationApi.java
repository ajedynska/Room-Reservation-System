package m223.reservationssystem.Controller;

import m223.reservationssystem.Model.Reservation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reservation")
public class ReservationApi {
    private ReservationRepo repository = new ReservationRepo();

    @GetMapping("/all")
    public List<Reservation> getAllReservationsBasicInfo() {

    }
}
