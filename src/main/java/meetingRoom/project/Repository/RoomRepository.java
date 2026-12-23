package meetingRoom.project.Repository;

import meetingRoom.project.Entites.Room;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoomRepository extends JpaRepository<Room, Long> {
}
