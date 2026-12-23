package meetingRoom.project.Repository;


import meetingRoom.project.Entites.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByDate(LocalDate date);
    boolean existsByRoomId(Long roomId);
}
