package meetingRoom.project;


import meetingRoom.project.Entites.Room;
import meetingRoom.project.Repository.RoomRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class MeetingRoomApplication {

	public static void main(String[] args) {
		SpringApplication.run(MeetingRoomApplication.class, args);
	}


	@Bean
	CommandLineRunner loadRooms(RoomRepository rooms) {
		return args -> {
			rooms.save(new Room("Alpha", 4, 1, false, false));
			rooms.save(new Room("Beta", 8, 1, true, false));
			rooms.save(new Room("Gamma", 12, 2, true, true));
			rooms.save(new Room("Delta", 20, 2, true, true));
		};
		};
	}
