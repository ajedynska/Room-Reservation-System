package m223.reservationssystem.Repository;

import m223.reservationssystem.Model.Reservation;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

}
